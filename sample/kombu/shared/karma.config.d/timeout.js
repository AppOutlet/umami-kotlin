// The Compose/Skiko wasm test bundle is large (~28MB) and can take a while to
// load in headless Chrome on loaded CI runners. Karma's default 30s
// browserNoActivityTimeout disconnects the browser before it reports any
// results ("Disconnected ... because no message in 30000 ms"), so allow more
// time for the page to boot and report back.
config.set({
    browserNoActivityTimeout: 120000,
});
