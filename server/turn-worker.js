// rxConnect's relay passwords: PeerJS's free relays are gone, and on 4G a direct connection is often blocked.
// Each call asks this Worker for Cloudflare TURN servers with a password that expires, so none sits in the app's code.
// Secrets (wrangler secret put): TURN_KEY_ID and TURN_KEY_TOKEN, from Cloudflare's dashboard (Realtime > TURN Server).
// shortcut: anyone who finds this URL can get a password and use the relay (1 TB/month free); add a check here if that happens.
export default {
  async fetch(req, env) {
    const cors = { 'Access-Control-Allow-Origin': '*', 'Content-Type': 'application/json' };
    if (req.method === 'OPTIONS') return new Response(null, { headers: cors });
    const r = await fetch(`https://rtc.live.cloudflare.com/v1/turn/keys/${env.TURN_KEY_ID.trim()}/credentials/generate-ice-servers`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${env.TURN_KEY_TOKEN.trim()}`, 'Content-Type': 'application/json' },
      body: JSON.stringify({ ttl: 86400 }), // a day: longer than any call
    });
    if (!r.ok) return new Response(JSON.stringify({ error: r.status }), { status: 502, headers: cors });
    const { iceServers } = await r.json();
    // Port 53 addresses: browsers block them and log errors, so they only slow the connection down.
    for (const s of iceServers) s.urls = [].concat(s.urls).filter(u => !/:53\b/.test(u));
    return new Response(JSON.stringify({ iceServers }), { headers: cors });
  },
};
