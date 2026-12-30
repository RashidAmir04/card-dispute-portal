import { useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

const next = { OPEN: ['IN_REVIEW'], IN_REVIEW: ['RESOLVED', 'REJECTED'] };

function App() {
  const [auth, setAuth] = useState('');
  const [user, setUser] = useState(null);
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');

  async function api(path, token = auth, options = {}) {
    const res = await fetch('/api' + path, {
      ...options,
      headers: { Authorization: token, 'Content-Type': 'application/json' },
    });
    if (!res.ok) throw new Error(`Request failed (${res.status}). Check your details and try again.`);
    return res.json();
  }
  const run = (fn) => async (e) => {
    e.preventDefault();
    setError('');
    try { await fn(e); } catch (err) { setError(err.message); }
  };
  const login = run(async (e) => {
    const f = e.target;
    const body = JSON.stringify({ username: f.username.value, password: f.password.value });
    const res = await api('/login', '', { method: 'POST', body });
    const token = 'Bearer ' + res.token;
    setUser(await api('/me', token));
    setAuth(token);
    setItems(await api('/disputes', token));
  });
  const create = run(async (e) => {
    const form = e.target;
    const body = JSON.stringify(Object.fromEntries(new FormData(form)));
    await api('/disputes', auth, { method: 'POST', body });
    form.reset();
    setItems(await api('/disputes'));
  });
  const move = (id, status) => run(async () => {
    await api(`/disputes/${id}/${status}`, auth, { method: 'PATCH' });
    setItems(await api('/disputes'));
  });

  return (
    <main>
      <h1>Card disputes</h1>
      {error && <p role="alert">{error}</p>}
      {!user && (
        <form onSubmit={login}>
          <input name="username" placeholder="customer or agent" required />
          <input name="password" type="password" placeholder="Password" required />
          <button>Sign in</button>
        </form>
      )}
      {user && !user.agent && (
        <form onSubmit={create}>
          <input name="merchant" placeholder="Merchant" required />
          <input name="amount" type="number" step="0.01" min="0.01" placeholder="Amount" required />
          <textarea name="reason" placeholder="What went wrong?" maxLength="1000" required />
          <button>Raise dispute</button>
        </form>
      )}
      {user && items.length === 0 && <p>No disputes yet.</p>}
      <ul>
        {items.map((d) => (
          <li key={d.id}>
            <strong>{d.merchant}: {d.amount}</strong>
            <div>{d.reason}</div>
            <small>{d.status}, {d.category}, {d.priority} priority</small>
            <div>
              {user.agent && (next[d.status] || []).map((s) => (
                <button key={s} onClick={move(d.id, s)}>Mark {s.toLowerCase().replace('_', ' ')}</button>
              ))}
            </div>
          </li>
        ))}
      </ul>
    </main>
  );
}
createRoot(document.getElementById('root')).render(<App />);
