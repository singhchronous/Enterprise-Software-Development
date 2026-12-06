// Loads Google Identity Services once and resolves with window.google.
let promise = null;

export function loadGoogle() {
  if (window.google?.accounts?.id) return Promise.resolve(window.google);
  if (promise) return promise;
  promise = new Promise((resolve, reject) => {
    const script = document.createElement('script');
    script.src = 'https://accounts.google.com/gsi/client';
    script.async = true;
    script.defer = true;
    script.onload = () => resolve(window.google);
    script.onerror = () => {
      promise = null;
      reject(new Error('Could not load Google sign-in. Check your internet connection.'));
    };
    document.head.appendChild(script);
  });
  return promise;
}
