import axios from 'axios';

const client = axios.create({ baseURL: 'http://localhost:8080/api', withCredentials: true });
client.interceptors.request.use(async (config) => {
    if (!['get', 'head', 'options'].includes((config.method || 'get').toLowerCase())) {
        if (!document.cookie.includes('XSRF-TOKEN=')) await client.get('/csrf');
        const token = document.cookie.split('; ').find((part) => part.startsWith('XSRF-TOKEN='))?.split('=')[1];
        if (token) config.headers['X-XSRF-TOKEN'] = decodeURIComponent(token);
    }
    return config;
});
const shop = {
    products: (params = {}) => client.get('/products', { params }), product: (id) => client.get(`/products/${id}`), categories: () => client.get('/categories'),
    cart: () => client.get('/cart'), add: (id, quantity = 1) => client.post(`/cart/items/${id}`, { quantity }),
    update: (id, quantity) => client.put(`/cart/items/${id}`, { quantity }), remove: (id) => client.delete(`/cart/items/${id}`),
    checkout: (checkoutToken) => client.post('/orders/checkout', { checkoutToken }), orders: () => client.get('/orders'), order: (id) => client.get(`/orders/${id}`),
    createProduct: (payload) => client.post('/admin/products', payload), updateProduct: (id, payload) => client.put(`/admin/products/${id}`, payload),
    deleteProduct: (id) => client.delete(`/admin/products/${id}`),
    createCategory: (name) => client.post('/admin/categories', { name }), updateCategory: (id, name) => client.put(`/admin/categories/${id}`, { name }),
    deleteCategory: (id) => client.delete(`/admin/categories/${id}`), adminOrders: () => client.get('/admin/orders'), stats: () => client.get('/admin/stats'),
};
export default shop;
