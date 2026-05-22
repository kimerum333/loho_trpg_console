import React from 'react';
import ReactDOM from 'react-dom/client';
import { ShieldCheck } from 'lucide-react';
import './styles.css';

function App() {
  return (
    <main className="app-shell">
      <section className="status-panel">
        <div className="brand-mark">
          <ShieldCheck size={22} />
        </div>
        <div>
          <h1>Loho CMS</h1>
          <p>Log Horizon TRPG operations dashboard</p>
        </div>
      </section>
    </main>
  );
}

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);

