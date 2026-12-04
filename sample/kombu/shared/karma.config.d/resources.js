const http = require('http');
const fs = require('fs');
const path = require('path');

function findProjectRoot(startDir) {
    let current = startDir;
    while (current && current !== path.parse(current).root) {
        if (fs.existsSync(path.join(current, 'settings.gradle.kts'))) {
            return current;
        }
        current = path.dirname(current);
    }
    return startDir;
}

const rootDir = findProjectRoot(config.basePath);
const mainResources = path.resolve(rootDir, 'sample/kombu/shared/build/processedResources/wasmJs/main/composeResources');
const testResources = path.resolve(rootDir, 'sample/kombu/shared/build/processedResources/wasmJs/test/composeResources');

const server = http.createServer((req, res) => {
    let reqPath = decodeURIComponent(req.url.split('?')[0]);
    if (reqPath.startsWith('/')) {
        reqPath = reqPath.substring(1);
    }

    const mainFile = path.resolve(mainResources, reqPath);
    const testFile = path.resolve(testResources, reqPath);

    let targetFile = null;
    if (fs.existsSync(mainFile) && fs.statSync(mainFile).isFile()) {
        targetFile = mainFile;
    } else if (fs.existsSync(testFile) && fs.statSync(testFile).isFile()) {
        targetFile = testFile;
    }

    if (targetFile) {
        res.writeHead(200, {
            'Content-Type': 'application/octet-stream',
            'Cache-Control': 'no-cache',
            'Access-Control-Allow-Origin': '*'
        });
        fs.createReadStream(targetFile).pipe(res);
    } else {
        res.writeHead(404, { 'Content-Type': 'text/plain' });
        res.end('Not found: ' + reqPath);
    }
});

config.proxies = config.proxies || {};

server.listen(0, '127.0.0.1', () => {
    const port = server.address().port;
    config.proxies['/composeResources/'] = 'http://127.0.0.1:' + port + '/';
    process.stdout.write('[Compose Resources Server] Listening on http://127.0.0.1:' + port + '/\n');
});
