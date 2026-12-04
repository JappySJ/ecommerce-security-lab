import { onRequest } from '../functions/api/[[path]]';

describe('same-origin API proxy', () => {
    afterEach(() => {
        jest.restoreAllMocks();
    });

    test('forwards method, query, body, cookies, and CSRF headers and preserves response', async () => {
        const upstreamHeaders = new Headers({
            'Content-Type': 'application/json',
            'X-Request-ID': 'request-123',
        });
        upstreamHeaders.append('Set-Cookie', 'JSESSIONID=session-value; Path=/; HttpOnly');
        upstreamHeaders.append('Set-Cookie', 'XSRF-TOKEN=csrf-value; Path=/api; HttpOnly');
        upstreamHeaders.getAll = (name) => name.toLowerCase() === 'set-cookie'
            ? ['JSESSIONID=session-value; Path=/; HttpOnly', 'XSRF-TOKEN=csrf-value; Path=/api; HttpOnly']
            : [];
        const upstream = {
            status: 201,
            statusText: 'Created',
            headers: upstreamHeaders,
            body: JSON.stringify({ ok: true }),
        };
        let forwardedBody;
        const fetchMock = jest.spyOn(global, 'fetch').mockImplementation(async (forwardedRequest) => {
            forwardedBody = await forwardedRequest.text();
            return upstream;
        });
        const request = {
            url: 'https://ecommerce-security-lab.pages.dev/api/orders/checkout?retry=1',
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                Cookie: 'JSESSIONID=session-value; XSRF-TOKEN=csrf-value',
                'X-XSRF-TOKEN': 'csrf-value',
                Origin: 'https://ecommerce-security-lab.pages.dev',
            },
            body: JSON.stringify({ checkoutToken: 'token-1' }),
        };

        const response = await onRequest({ request });
        const forwarded = fetchMock.mock.calls[0][0];
        const sentCookies = response.headers.get('Set-Cookie').split(/, (?=[^;,]+=)/);

        expect(forwarded.url).toBe('https://ecommerce-security-lab.onrender.com/api/orders/checkout?retry=1');
        expect(forwarded.method).toBe('POST');
        expect(forwarded.headers.get('Cookie')).toContain('JSESSIONID=session-value');
        expect(forwarded.headers.get('X-XSRF-TOKEN')).toBe('csrf-value');
        expect(forwardedBody).toBe(JSON.stringify({ checkoutToken: 'token-1' }));
        expect(response.status).toBe(201);
        expect(response.headers.get('X-Request-ID')).toBe('request-123');
        expect(await response.json()).toEqual({ ok: true });
        expect(sentCookies).toHaveLength(2);
        expect(sentCookies[0]).toContain('HttpOnly');
        expect(sentCookies[0]).toContain('Secure');
        expect(sentCookies[0]).toContain('SameSite=Lax');
        expect(sentCookies[1]).not.toContain('HttpOnly');
        expect(sentCookies[1]).toContain('Path=/');
        expect(sentCookies[1]).toContain('Secure');
    });

    test('preserves GET requests and their query string', async () => {
        const fetchMock = jest.spyOn(global, 'fetch').mockResolvedValue(new Response('[]', { status: 200 }));
        const request = new Request('https://ecommerce-security-lab.pages.dev/api/products?page=2&sort=name');

        await onRequest({ request });

        expect(fetchMock.mock.calls[0][0].url)
            .toBe('https://ecommerce-security-lab.onrender.com/api/products?page=2&sort=name');
        expect(fetchMock.mock.calls[0][0].method).toBe('GET');
    });
});
