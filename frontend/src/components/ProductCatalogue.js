import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import shop from '../services/shop.service';

export default function ProductCatalogue({ isLoggedIn }) {
    const [pageData, setPageData] = useState({ items: [], page: 0, totalPages: 0, totalItems: 0 });
    const [categories, setCategories] = useState([]);
    const [search, setSearch] = useState(''); const [categoryId, setCategoryId] = useState('');
    const [minPrice, setMinPrice] = useState(''); const [maxPrice, setMaxPrice] = useState('');
    const [sort, setSort] = useState('newest'); const [page, setPage] = useState(0);
    const [loading, setLoading] = useState(true); const [error, setError] = useState('');
    useEffect(() => { shop.categories().then((response) => setCategories(response.data)).catch(() => setError('Categories could not be loaded.')); }, []);
    useEffect(() => {
        let active = true; setLoading(true); setError('');
        const timer = setTimeout(() => shop.products({ search: search || undefined, categoryId: categoryId || undefined,
            minPrice: minPrice || undefined, maxPrice: maxPrice || undefined, sort, page, size: 12 })
            .then((response) => { if (active) setPageData(response.data); })
            .catch(() => { if (active) setError('Products could not be loaded. Check your filters and try again.'); })
            .finally(() => { if (active) setLoading(false); }), 250);
        return () => { active = false; clearTimeout(timer); };
    }, [search, categoryId, minPrice, maxPrice, sort, page]);
    const add = async (id) => { try { await shop.add(id); setError('Item added to your cart.'); } catch { setError('Could not add this item. Sign in and check available stock.'); } };
    const resetPage = (setter) => (event) => { setter(event.target.value); setPage(0); };
    return <main className="shop-page">
        <header className="shop-hero"><div><span className="eyebrow">THE EVERYDAY EDIT · SPRING COLLECTION</span><h1>Good things for<br/><em>every day.</em></h1><p>Useful, well-made essentials for your home, work and weekend.</p><a href="#catalogue" className="shop-button">Explore the collection</a></div><div className="hero-art" aria-hidden="true"><span>ED.</span><i>Objects for living</i></div></header>
        <div className="shop-benefits"><span>Thoughtful materials</span><span>Simple, honest pricing</span><span>Free shipping over $75</span></div>
        <section id="catalogue" className="catalogue-section"><header className="catalogue-heading"><div><span className="eyebrow">THE COLLECTION</span><h2>Find your next favorite.</h2></div><span className="muted">{pageData.totalItems} considered essentials</span></header>
            <div className="catalogue-controls"><input aria-label="Search products" type="search" placeholder="Search the collection" value={search} onChange={resetPage(setSearch)}/>
                <select aria-label="Filter by category" value={categoryId} onChange={resetPage(setCategoryId)}><option value="">All categories</option>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select>
                <input aria-label="Minimum price" type="number" min="0" step="0.01" placeholder="Min $" value={minPrice} onChange={resetPage(setMinPrice)}/>
                <input aria-label="Maximum price" type="number" min="0" step="0.01" placeholder="Max $" value={maxPrice} onChange={resetPage(setMaxPrice)}/>
                <select aria-label="Sort products" value={sort} onChange={resetPage(setSort)}><option value="newest">Newest</option><option value="popular">Popular</option><option value="price_asc">Price: low to high</option><option value="price_desc">Price: high to low</option></select></div>
            {error && <p className="shop-notice" role="alert">{error}</p>}
            {loading ? <p className="empty-state" role="status">Finding good things…</p> : pageData.items.length === 0 ? <p className="empty-state">No items match those filters. Try a different search.</p> : <section className="product-grid">{pageData.items.map((product, index) => <article className="product-card" key={product.id}>
                <Link to={`/products/${product.id}`} className={`product-art art-${index % 6}`} aria-label={`View ${product.name}`}><span>{product.category.name.slice(0, 1)}</span><small>{product.category.name}</small></Link>
                <span className="eyebrow">{product.category.name}</span><h3><Link to={`/products/${product.id}`}>{product.name}</Link></h3><p>{product.description}</p>
                <footer><strong>${Number(product.price).toFixed(2)}</strong>{isLoggedIn ? <button className="shop-button" onClick={() => add(product.id)} disabled={product.stock < 1}>{product.stock ? 'Add to bag' : 'Sold out'}</button> : <Link className="shop-button" to={`/products/${product.id}`}>View item</Link>}</footer>
            </article>)}</section>}
            {!loading && pageData.totalPages > 1 && <nav className="pagination" aria-label="Product pages"><button className="text-button" disabled={page <= 0} onClick={() => setPage(page - 1)}>← Previous</button><span>Page {page + 1} of {pageData.totalPages}</span><button className="text-button" disabled={page + 1 >= pageData.totalPages} onClick={() => setPage(page + 1)}>Next →</button></nav>}
        </section>
    </main>;
}
