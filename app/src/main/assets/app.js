/**
 * WebView Exit Logic
 */
function exitGame() {
    // Calls the bridge defined in Kotlin
    if (window.Android && typeof window.Android.exit === 'function') {
        window.Android.exit();
    } else {
        // Fallback for browser testing
        window.history.back();
    }
}

class Tile {
    constructor(x, y, value) {
        this.x = x; this.y = y; this.value = value;
        this.element = document.createElement('div');
        this.element.className = `tile tile-${value}`;
        this.element.textContent = value;
        this.updatePosition();
    }
    updatePosition() {
        const tx = `calc(${this.x} * (var(--tile-size) + var(--grid-gap)))`;
        const ty = `calc(${this.y} * (var(--tile-size) + var(--grid-gap)))`;
        this.element.style.setProperty('--curr-pos', `translate(${tx}, ${ty})`);
        this.element.style.transform = `translate(${tx}, ${ty})`;
    }
    updateValue(val, merged = false) {
        this.value = val;
        setTimeout(() => {
            this.element.textContent = val;
            this.element.className = `tile tile-${val > 2048 ? 'super' : val} ${merged ? 'merged' : ''}`;
        }, 50);
    }
    remove() {
        this.element.style.opacity = '0';
        setTimeout(() => this.element.remove(), 100);
    }
}

const game = {
    grid: [], score: 0, best: localStorage.getItem('2048-best') || 0,
    history: null, won: false, over: false, continued: false, isMoving: false,

    init() {
        document.getElementById('grid-bg').innerHTML = '<div class="grid-cell"></div>'.repeat(16);
        this.load();
    },

    reset() {
        localStorage.removeItem('2048-saved-game');
        this.load();
    },

    load() {
        document.getElementById('tile-container').innerHTML = '';
        document.getElementById('overlay').style.display = 'none';
        const saved = localStorage.getItem('2048-saved-game');

        if (saved) {
            const s = JSON.parse(saved);
            // Load state but do NOT trigger the overlay visuals yet
            Object.assign(this, { 
                score: s.score, 
                won: s.won, 
                over: s.over, 
                continued: s.continued, 
                history: s.history 
            });
            this.grid = s.grid.map(row => row.map(c => c ? new Tile(c.x, c.y, c.v) : null));
            this.grid.flat().forEach(t => t && document.getElementById('tile-container').appendChild(t.element));
            
            // Note: We skip calling this.gameOver() or this.winGame() here 
            // so the user can see the board clearly on reload.
        } else {
            this.grid = Array(4).fill().map(() => Array(4).fill(null));
            this.score = 0; this.won = this.over = this.continued = false; this.history = null;
            this.addTile(); this.addTile();
        }
        this.updateUI();
    },

    addTile() {
        const empty = [];
        for (let r = 0; r < 4; r++) for (let c = 0; c < 4; c++) if (!this.grid[r][c]) empty.push({ r, c });
        if (empty.length) {
            const { r, c } = empty[Math.floor(Math.random() * empty.length)];
            const t = new Tile(c, r, Math.random() < 0.9 ? 2 : 4);
            t.element.classList.add('new');
            this.grid[r][c] = t;
            document.getElementById('tile-container').appendChild(t.element);
        }
    },

    move(dir) {
        // TRIGGER OVERLAY ON SWIPE: If game is over, the swipe triggers the visual overlay
        if (this.over) {
            this.gameOver();
            return;
        }
        // If won (and not continued), swipe triggers the win overlay
        if (this.won && !this.continued) {
            this.winGame();
            return;
        }

        if (this.isMoving) return;
        this.isMoving = true; setTimeout(() => this.isMoving = false, 120);

        const prev = { score: this.score, grid: this.grid.map(row => row.map(t => t ? { x: t.x, y: t.y, v: t.value } : null)) };
        let moved = false;
        const vectors = { up: [-1, 0], down: [1, 0], left: [0, -1], right: [0, 1] }[dir];
        const traverseR = vectors[0] === 1 ? [3, 2, 1, 0] : [0, 1, 2, 3];
        const traverseC = vectors[1] === 1 ? [3, 2, 1, 0] : [0, 1, 2, 3];
        const mergedSet = new Set();

        traverseR.forEach(r => traverseC.forEach(c => {
            const t = this.grid[r][c]; if (!t) return;
            let currR = r, currC = c;
            while (true) {
                const nR = currR + vectors[0], nC = currC + vectors[1];
                if (nR < 0 || nR >= 4 || nC < 0 || nC >= 4) break;
                const target = this.grid[nR][nC];
                if (!target) {
                    this.grid[currR][currC] = null; this.grid[nR][nC] = t;
                    t.x = nC; t.y = nR; currR = nR; currC = nC; moved = true;
                } else if (target.value === t.value && !mergedSet.has(target)) {
                    this.grid[currR][currC] = null; this.grid[nR][nC] = t;
                    t.x = nC; t.y = nR; t.updateValue(t.value * 2, true);
                    mergedSet.add(t); this.score += t.value; moved = true;
                    setTimeout(() => target.remove(), 100); break;
                } else break;
            }
            t.updatePosition();
        }));

        if (moved) {
            this.history = prev; this.addTile();
            if (this.grid.flat().some(t => t?.value === 2048) && !this.continued) this.winGame();
            if (!this.canMove()) this.gameOver();
            this.save(); this.updateUI();
        }
    },

    updateUI() {
        document.getElementById('score').textContent = this.score;
        if (this.score > this.best) { this.best = this.score; localStorage.setItem('2048-best', this.best); }
        document.getElementById('best').textContent = this.best;
        // Undo stays disabled if the game state is 'over'
        document.getElementById('undo-btn').disabled = !this.history || this.over;
    },

    save() {
        localStorage.setItem('2048-saved-game', JSON.stringify({
            score: this.score, won: this.won, over: this.over, continued: this.continued, history: this.history,
            grid: this.grid.map(row => row.map(t => t ? { x: t.x, y: t.y, v: t.value } : null))
        }));
    },

    undo() {
        if (this.history && !this.over) {
            const s = this.history;
            Object.assign(this, { score: s.score, history: null });
            this.grid = s.grid.map(row => row.map(c => c ? new Tile(c.x, c.y, c.v) : null));
            document.getElementById('tile-container').innerHTML = '';
            this.grid.flat().forEach(t => t && document.getElementById('tile-container').appendChild(t.element));
            this.save(); this.updateUI();
        }
    },

    canMove() {
        for (let r = 0; r < 4; r++) for (let c = 0; c < 4; c++) {
            if (!this.grid[r][c]) return true;
            const v = this.grid[r][c].value;
            if (r < 3 && this.grid[r + 1][c]?.value === v) return true;
            if (c < 3 && this.grid[r][c + 1]?.value === v) return true;
        }
        return false;
    },

    winGame() { this.won = true; this.showOverlay("You Win!", true); },
    gameOver() { this.over = true; this.showOverlay("Game Over!", false); },

    showOverlay(msg, showKeep) {
        document.getElementById('status-msg').textContent = msg;
        document.getElementById('overlay').style.display = 'flex';
        document.getElementById('keep-going').style.display = showKeep ? 'block' : 'none';
        this.updateUI();
    },

    keepGoing() {
        this.continued = true;
        document.getElementById('overlay').style.display = 'none';
        this.save();
    }
};

// Events
let tsX, tsY;
window.addEventListener('touchstart', e => { tsX = e.touches[0].clientX; tsY = e.touches[0].clientY; }, { passive: false });
window.addEventListener('touchmove', e => {
    if (!tsX || !tsY) return;
    const dx = e.touches[0].clientX - tsX, dy = e.touches[0].clientY - tsY;
    if (Math.max(Math.abs(dx), Math.abs(dy)) > 30) {
        game.move(Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : (dy > 0 ? 'down' : 'up'));
        tsX = tsY = null;
    }
    e.preventDefault();
}, { passive: false });

window.addEventListener('keydown', e => {
    const m = { ArrowUp: 'up', ArrowDown: 'down', ArrowLeft: 'left', ArrowRight: 'right' };
    if (m[e.key]) { e.preventDefault(); game.move(m[e.key]); }
});

game.init();