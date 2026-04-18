import FingerprintJS from '@fingerprintjs/fingerprintjs';
import { useEffect, useMemo, useRef, useState } from 'react';
import { fetchDashboard, stitchGuest, trackEvent } from './api';

function generateSessionId() {
  return `sess_${Date.now()}_${Math.random().toString(36).substring(2, 11)}`;
}

function detectBrowserType(userAgent) {
  if (/Edge/i.test(userAgent)) return 'Edge';
  if (/Chrome/i.test(userAgent) && !/Chromium/i.test(userAgent)) return 'Chrome';
  if (/Safari/i.test(userAgent) && !/Chrome/i.test(userAgent)) return 'Safari';
  if (/Firefox/i.test(userAgent)) return 'Firefox';
  if (/Opera|OPR/i.test(userAgent)) return 'Opera';
  return 'Other';
}

function detectOSType(userAgent, platform) {
  if (/Windows/i.test(userAgent)) return 'Windows';
  if (/iPhone|iPad|iPod/i.test(userAgent)) return 'iOS';
  if (/Mac/i.test(userAgent)) return 'macOS';
  if (/Android/i.test(userAgent)) return 'Android';
  if (/Linux/i.test(userAgent)) return 'Linux';
  if (/X11/i.test(userAgent)) return 'Unix';
  return 'Other';
}

function detectDeviceType(width, userAgent, maxTouchPoints) {
  if (/iPhone|iPad|iPod|Android|Mobile/i.test(userAgent) || maxTouchPoints > 4) {
    return width < 768 ? 'Mobile' : 'Tablet';
  }
  return width < 1024 && width < window.outerWidth ? 'Tablet' : 'Desktop';
}

function captureClientContext() {
  const screen = window.screen;
  const plugins = Array.from(navigator.plugins || []);
  const webdriver = Boolean(navigator.webdriver);
  const userAgent = navigator.userAgent;
  const platform = navigator.platform;

  return {
    sessionId: generateSessionId(),
    browser: {
      userAgent,
      language: navigator.language,
      platform,
      timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
      browserType: detectBrowserType(userAgent),
      osType: detectOSType(userAgent, platform),
      osVersion: platform,
    },
    screen: {
      width: screen.width,
      height: screen.height,
      availWidth: screen.availWidth,
      availHeight: screen.availHeight,
      colorDepth: screen.colorDepth,
      devicePixelRatio: window.devicePixelRatio,
      deviceType: detectDeviceType(screen.width, userAgent, navigator.maxTouchPoints ?? 0),
    },
    botSignals: {
      webdriver,
      pluginsCount: plugins.length,
      hasPlugins: plugins.length > 0,
      headlessHint: /HeadlessChrome|PhantomJS|SlimerJS/i.test(userAgent),
    },
    hardwareConcurrency: navigator.hardwareConcurrency ?? null,
    deviceMemory: navigator.deviceMemory ?? null,
    maxTouchPoints: navigator.maxTouchPoints ?? null,
  };
}

function formatDate(value) {
  if (!value) return 'n/a';
  const date = new Date(value);
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

function formatTime(ms) {
  if (!ms) return 'n/a';
  return ms < 1000 ? ms + 'ms' : (ms / 1000).toFixed(1) + 's';
}

export default function App() {
  const [fingerprintId, setFingerprintId] = useState('');
  const [sessionId, setSessionId] = useState('');
  const [dashboard, setDashboard] = useState(null);
  const [error, setError] = useState('');
  const [eventStatus, setEventStatus] = useState('');
  const fingerprintRef = useRef('');
  const startTimeRef = useRef(Date.now());

  const clientContext = useMemo(() => captureClientContext(), []);

  useEffect(() => {
    setSessionId(clientContext.sessionId);
  }, [clientContext.sessionId]);

  async function refreshDashboard() {
    const data = await fetchDashboard();
    setDashboard(data);
  }

  async function sendTrackedEvent(eventType, payload = {}, useBeacon = false) {
    const currentFingerprintId = fingerprintRef.current || fingerprintId;
    if (!currentFingerprintId) return null;

    const result = await trackEvent(
      {
        fingerprintId: currentFingerprintId,
        visitorId: currentFingerprintId,
        eventType,
        path: window.location.pathname,
        url: window.location.href,
        title: document.title,
        referrer: document.referrer || null,
        durationMs: payload.durationMs ?? null,
        payload,
        clientContext,
      },
      useBeacon,
    );

    setEventStatus(`${eventType} captured`);
    setTimeout(() => setEventStatus(''), 3000);
    return result;
  }

  useEffect(() => {
    let mounted = true;

    const init = async () => {
      try {
        const fp = await FingerprintJS.load();
        const result = await fp.get();

        if (!mounted) return;

        fingerprintRef.current = result.visitorId;
        setFingerprintId(result.visitorId);
        
        await sendTrackedEvent('page_view', {
          visitorId: result.visitorId,
          entryPoint: window.location.pathname,
        });

        try {
          await refreshDashboard();
        } catch (dashboardErr) {
          setError(dashboardErr instanceof Error ? dashboardErr.message : String(dashboardErr));
        }
      } catch (err) {
        setError(err instanceof Error ? err.message : String(err));
      }
    };

    init();

    const onVisibilityChange = () => {
      if (document.visibilityState === 'hidden' && fingerprintRef.current) {
        sendTrackedEvent('page_hidden', { durationMs: Date.now() - startTimeRef.current }, true);
      }
      if (document.visibilityState === 'visible') {
        startTimeRef.current = Date.now();
      }
    };

    const onBeforeUnload = () => {
      if (fingerprintRef.current) {
        sendTrackedEvent('page_leave', { durationMs: Date.now() - startTimeRef.current }, true);
      }
    };

    document.addEventListener('visibilitychange', onVisibilityChange);
    window.addEventListener('beforeunload', onBeforeUnload);

    return () => {
      mounted = false;
      document.removeEventListener('visibilitychange', onVisibilityChange);
      window.removeEventListener('beforeunload', onBeforeUnload);
    };
  }, []);

  const handleTrackClick = async () => {
    try {
      await sendTrackedEvent('button_click', { label: 'track-demo' });
      await new Promise(r => setTimeout(r, 300));
      await refreshDashboard();
    } catch (err) {
      setError(err instanceof Error ? err.message : String(err));
    }
  };

  const handleStitch = async () => {
    if (!fingerprintId) return;
    try {
      await stitchGuest({
        fingerprintId,
        userId: 'user_' + Math.random().toString(36).substring(7),
      });
      await refreshDashboard();
      setEventStatus('Account stitched successfully');
    } catch (err) {
      setError(err instanceof Error ? err.message : String(err));
    }
  };

  return (
    <main className="app-container">
      {/* Header */}
      <header className="app-header">
        <div className="header-content">
          <h1>Browser Fingerprint Tracker</h1>
        </div>
      </header>

      {/* Main Content */}
      <div className="app-content">
        {/* Session Info Card */}
        <section className="card info-card">
          <h2>Current Session</h2>
          <div className="info-grid">
            <div className="info-item">
              <label>Fingerprint ID</label>
              <code>{fingerprintId || 'Loading...'}</code>
            </div>
            <div className="info-item">
              <label>Session ID</label>
              <code>{sessionId || 'Loading...'}</code>
            </div>
            <div className="info-item">
              <label>Browser</label>
              <span>{clientContext.browser.browserType}</span>
            </div>
            <div className="info-item">
              <label>OS</label>
              <span>{clientContext.browser.osType}</span>
            </div>
            <div className="info-item">
              <label>Device</label>
              <span>{clientContext.screen.deviceType}</span>
            </div>
            <div className="info-item">
              <label>Screen</label>
              <span>{clientContext.screen.width}×{clientContext.screen.height}</span>
            </div>
            <div className="info-item">
              <label>CPU Cores</label>
              <span>{clientContext.hardwareConcurrency || 'N/A'}</span>
            </div>
            <div className="info-item">
              <label>Memory</label>
              <span>{clientContext.deviceMemory ? clientContext.deviceMemory + ' GB' : 'N/A'}</span>
            </div>
            <div className="info-item">
              <label>Language</label>
              <span>{clientContext.browser.language || 'N/A'}</span>
            </div>
            <div className="info-item">
              <label>Platform</label>
              <span>{clientContext.browser.platform || 'N/A'}</span>
            </div>
            <div className="info-item">
              <label>Timezone</label>
              <span>{clientContext.browser.timezone || 'N/A'}</span>
            </div>
            <div className="info-item">
              <label>Color Depth</label>
              <span>{clientContext.screen.colorDepth}</span>
            </div>
          </div>
          <div className="card-actions">
            <button className="btn btn-primary" onClick={handleTrackClick}>Track Event</button>
            <button className="btn btn-secondary" onClick={handleStitch}>Stitch Account</button>
            <button className="btn btn-secondary" onClick={refreshDashboard}>Refresh Data</button>
          </div>
          {eventStatus && <div className="status-message success">{eventStatus}</div>}
          {error && <div className="status-message error">{error}</div>}
        </section>

        {/* Analytics Grid */}
        {dashboard && (
          <>
            <section className="stats-grid">
              <div className="stat-card">
                <div className="stat-label">Total Sessions</div>
                <div className="stat-value">{dashboard.totalSessions}</div>
              </div>
              <div className="stat-card">
                <div className="stat-label">Total Events</div>
                <div className="stat-value">{dashboard.totalEvents}</div>
              </div>
              <div className="stat-card">
                <div className="stat-label">Avg Events/Session</div>
                <div className="stat-value">
                  {(dashboard.totalEvents / dashboard.totalSessions || 0).toFixed(1)}
                </div>
              </div>
              <div className="stat-card">
                <div className="stat-label">Recent Sessions</div>
                <div className="stat-value">{dashboard.recentSessions.length}</div>
              </div>
              <div className="stat-card">
                <div className="stat-label">Recent Events</div>
                <div className="stat-value">{dashboard.recentEvents.length}</div>
              </div>
            </section>

            {/* Recent Sessions */}
            <section className="card">
              <h2>Recent Sessions</h2>
              <div className="table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Fingerprint ID</th>
                      <th>Status</th>
                      <th>Events</th>
                      <th>Bot Score</th>
                      <th>Last Activity</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dashboard.recentSessions.length === 0 ? (
                      <tr><td colSpan="5" className="empty-row">No sessions yet</td></tr>
                    ) : (
                      dashboard.recentSessions.map((session) => (
                        <tr key={session.id || session.fingerprintId}>
                          <td><code className="fp-code">{session.fingerprintId}</code></td>
                          <td>
                            <span className={`badge ${session.stitchedUserId ? 'stitched' : 'guest'}`}>
                              {session.stitchedUserId ? 'Stitched' : 'Guest'}
                            </span>
                          </td>
                          <td>{session.eventCount}</td>
                          <td>
                            <span className={`score ${session.botScore > 50 ? 'high' : session.botScore > 20 ? 'medium' : 'low'}`}>
                              {session.botScore}
                            </span>
                          </td>
                          <td>{formatDate(session.lastSeen)}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </section>

            {/* Session Details */}
            {dashboard.recentSessions.length > 0 && (
              <section className="card">
                <h2>Session Details</h2>
                <div className="session-details">
                  {dashboard.recentSessions.slice(0, 1).map((session) => (
                    <div key={session.id} className="detail-box">
                      <div className="detail-row">
                        <span className="label">Browser:</span>
                        <span>{session.browser?.browserType || 'Unknown'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">OS:</span>
                        <span>{session.browser?.osType || 'Unknown'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Screen:</span>
                        <span>{session.screen?.width}×{session.screen?.height}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">First Seen:</span>
                        <span>{formatDate(session.firstSeen)}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Last Seen:</span>
                        <span>{formatDate(session.lastSeen)}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Language:</span>
                        <span>{session.browser?.language || 'Unknown'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Timezone:</span>
                        <span>{session.browser?.timezone || 'Unknown'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">First IP:</span>
                        <span>{session.firstIp || 'Unknown'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Last IP:</span>
                        <span>{session.lastIp || 'Unknown'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Last URL:</span>
                        <span>{session.lastUrl || 'N/A'}</span>
                      </div>
                      <div className="detail-row">
                        <span className="label">Duration:</span>
                        <span>{formatTime(new Date(session.lastSeen) - new Date(session.firstSeen))}</span>
                      </div>
                    </div>
                  ))}
                </div>
              </section>
            )}

          </>
        )}
      </div>
    </main>
  );
}
