const backendUrl = 'http://localhost:8080/api/events';
const statusEl = document.getElementById('status');
const actionButton = document.getElementById('actionButton');
let pageLoadTime = Date.now();

function updateStatus(message) {
  statusEl.textContent = message;
}

function getStoredFingerprint() {
  try {
    return window.localStorage.getItem('guestFingerprintId');
  } catch (error) {
    return null;
  }
}

function setStoredFingerprint(id) {
  try {
    window.localStorage.setItem('guestFingerprintId', id);
  } catch (error) {
    // ignore storage failures
  }
}

async function sendEvent(eventType, metadata = {}) {
  const fingerprintId = getStoredFingerprint();
  if (!fingerprintId) {
    updateStatus('Missing fingerprint ID; event not sent.');
    return;
  }

  const payload = {
    fingerprintId,
    eventType,
    pageUrl: window.location.pathname,
    timestamp: new Date().toISOString(),
    metadata,
  };

  try {
    const response = await fetch(backendUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }

    updateStatus(`Sent event: ${eventType}`);
  } catch (error) {
    updateStatus(`Failed to send event: ${error.message}`);
  }
}

async function initializeFingerprint() {
  updateStatus('Loading FingerprintJS...');
  const fpPromise = window.FingerprintJS.load();

  try {
    const fp = await fpPromise;
    const result = await fp.get();
    const fingerprintId = result.visitorId;
    setStoredFingerprint(fingerprintId);
    updateStatus(`Fingerprint ready: ${fingerprintId}`);
    sendEvent('page_view', {
      title: document.title,
      screen: `${window.screen.width}x${window.screen.height}`,
      userAgent: navigator.userAgent,
    });
  } catch (error) {
    updateStatus(`Fingerprint initialization failed: ${error.message}`);
  }
}

actionButton.addEventListener('click', () => {
  sendEvent('click', { label: 'Demo button', time: new Date().toISOString() });
});

window.addEventListener('beforeunload', () => {
  const elapsed = Math.round((Date.now() - pageLoadTime) / 1000);
  const payload = {
    fingerprintId: getStoredFingerprint(),
    eventType: 'time_on_page',
    pageUrl: window.location.pathname,
    timestamp: new Date().toISOString(),
    metadata: { secondsOnPage: elapsed },
  };

  const blob = new Blob([JSON.stringify(payload)], { type: 'application/json' });
  navigator.sendBeacon(backendUrl, blob);
});

initializeFingerprint();
