const BACKEND_ORIGIN = 'https://ecommerce-security-lab.onrender.com';
const REQUEST_HOP_BY_HOP_HEADERS = [
    'connection',
    'content-length',
    'host',
    'keep-alive',
    'proxy-authenticate',
    'proxy-authorization',
    'te',
    'trailer',
    'transfer-encoding',
    'upgrade',
];

function getSetCookieHeaders(headers) {
    if (typeof headers.getAll === 'function') return headers.getAll('Set-Cookie');
    if (typeof headers.getSetCookie === 'function') return headers.getSetCookie();
    const cookie = headers.get('Set-Cookie');
    return cookie ? [cookie] : [];
}

function prepareCookieForPages(cookie) {
    const parts = cookie.split(';').map((part) => part.trim());
    const name = parts[0].slice(0, parts[0].indexOf('=')).toLowerCase();
    const attributes = parts.slice(1).filter((attribute) => {
        const attributeName = attribute.split('=', 1)[0].trim().toLowerCase();
        return !['domain', 'secure', 'samesite', 'path'].includes(attributeName)
            && !(name === 'xsrf-token' && attributeName === 'httponly');
    });

    attributes.push('Path=/', 'Secure', 'SameSite=Lax');
    if (name === 'jsessionid' && !attributes.some((attribute) => attribute.toLowerCase() === 'httponly')) {
        attributes.push('HttpOnly');
    }
    return [parts[0], ...attributes].join('; ');
}

export async function onRequest({ request }) {
    const incomingUrl = new URL(request.url);
    const upstreamUrl = new URL(`${incomingUrl.pathname}${incomingUrl.search}`, BACKEND_ORIGIN);
    const headers = new Headers(request.headers);
    REQUEST_HOP_BY_HOP_HEADERS.forEach((name) => headers.delete(name));

    const upstreamRequest = new Request(upstreamUrl.toString(), {
        method: request.method,
        headers,
        body: ['GET', 'HEAD'].includes(request.method.toUpperCase()) ? undefined : request.body,
        redirect: 'manual',
    });
    const upstreamResponse = await fetch(upstreamRequest);
    const responseHeaders = new Headers(upstreamResponse.headers);
    const cookies = getSetCookieHeaders(upstreamResponse.headers);
    responseHeaders.delete('Set-Cookie');
    cookies.forEach((cookie) => responseHeaders.append('Set-Cookie', prepareCookieForPages(cookie)));

    return new Response(upstreamResponse.body, {
        status: upstreamResponse.status,
        statusText: upstreamResponse.statusText,
        headers: responseHeaders,
    });
}
