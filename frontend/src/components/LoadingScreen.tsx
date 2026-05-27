import { ShieldCheck } from 'lucide-react';

export function LoadingScreen() {
  return (
    <main className="loading-screen">
      <ShieldCheck size={28} />
      <span>Loho TRPG Console</span>
    </main>
  );
}
