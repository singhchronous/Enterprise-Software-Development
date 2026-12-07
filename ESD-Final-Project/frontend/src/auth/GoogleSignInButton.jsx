import { useEffect, useRef, useState } from 'react';
import { loadGoogle } from './loadGoogle.js';

/**
 * Renders Google's own "Sign in with Google" button. When the user signs in,
 * onCredential receives Google's ID token (a JWT).
 */
export default function GoogleSignInButton({ clientId, onCredential }) {
  const divRef = useRef(null);
  // Always call the latest handler, so the effect only depends on clientId.
  const handlerRef = useRef(onCredential);
  handlerRef.current = onCredential;
  const [loadError, setLoadError] = useState(null);

  useEffect(() => {
    let ignore = false;
    const div = divRef.current;
    loadGoogle()
      .then((google) => {
        if (ignore) return;
        google.accounts.id.initialize({
          client_id: clientId,
          callback: (response) => handlerRef.current(response.credential),
        });
        google.accounts.id.renderButton(div, { theme: 'outline', size: 'large', text: 'signin_with', width: 280 });
      })
      .catch((err) => {
        if (!ignore) setLoadError(err.message);
      });
    return () => {
      ignore = true;
      if (div) div.innerHTML = ''; // StrictMode runs effects twice in development
    };
  }, [clientId]);

  return (
    <>
      <div ref={divRef} className="google-button" />
      {loadError && <p className="error">{loadError}</p>}
    </>
  );
}
