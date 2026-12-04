import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

const client = axios.create({
    baseURL: API_URL,
    withCredentials: true,
});

client.interceptors.request.use(async (config) => {
    if (!['get', 'head', 'options'].includes((config.method || 'get').toLowerCase())) {
        if (!document.cookie.includes('XSRF-TOKEN=')) {
            await client.get('/csrf');
        }
        const token = document.cookie
            .split('; ')
            .find((part) => part.startsWith('XSRF-TOKEN='))
            ?.split('=')[1];
        if (token) {
            config.headers['X-XSRF-TOKEN'] = decodeURIComponent(token);
        }
    }
    return config;
});

class AuthService {
    register(username, password) {
        return client.post('/register', { username, password });
    }

    login(username, password) {
        return client.post('/login', { username, password });
    }

    account() {
        return client.get('/account');
    }

    logout() {
        return client.post('/logout');
    }

    deleteUser() {
        return client.delete('/account');
    }
}

const authService = new AuthService();

export default authService;
