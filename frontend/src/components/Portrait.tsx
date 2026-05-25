import { useState } from 'react';

export function Portrait({ src, name, large = false }: { src: string; name: string; large?: boolean }) {
  const [failed, setFailed] = useState(false);

  return (
    <div className={large ? 'portrait large' : 'portrait'}>
      {!failed && src ? (
        <img alt={`${name} portrait`} src={src} onError={() => setFailed(true)} />
      ) : (
        <span>{name.slice(0, 2).toUpperCase()}</span>
      )}
    </div>
  );
}
