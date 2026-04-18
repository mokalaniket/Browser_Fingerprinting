const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `Request failed with ${response.status}`);
  }

  return response.json();
}

export function trackEvent(payload, useBeacon = false) {
  const body = JSON.stringify(payload);

  if (useBeacon && navigator.sendBeacon) {
    const blob = new Blob([body], { type: 'application/json' });
    navigator.sendBeacon(`${API_BASE_URL}/api/guest/events`, blob);
    return Promise.resolve({ ok: true });
  }

  return request('/api/guest/events', {
    method: 'POST',
    body,
  });
}

export function fetchDashboard() {
  return request('/api/guest/dashboard?sessionLimit=8&eventLimit=10');
}

export function stitchGuest(payload) {
  return request('/api/guest/stitch', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}
