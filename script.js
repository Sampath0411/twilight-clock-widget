// Twilight Clock Widget — live time + date, styled after the reference widget.
const hourEl = document.getElementById('hour');
const minEl  = document.getElementById('minute');
const ampmEl = document.getElementById('ampm');
const dateEl = document.getElementById('date');
const secEl  = document.getElementById('seconds');
let use24h = false;

const pad = n => String(n).padStart(2, '0');

function tick() {
  const now = new Date();
  let h = now.getHours();
  if (use24h) {
    ampmEl.textContent = '';
  } else {
    ampmEl.textContent = h >= 12 ? 'PM' : 'AM';
    h = h % 12 || 12;
  }
  hourEl.textContent = pad(h);
  minEl.textContent  = pad(now.getMinutes());
  secEl.textContent  = ':' + pad(now.getSeconds());

  const days   = ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'];
  const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
  dateEl.textContent = `${days[now.getDay()]}, ${months[now.getMonth()]} ${pad(now.getDate())}`;
}
tick();
setInterval(tick, 1000);

document.getElementById('widget').addEventListener('click', () => { use24h = !use24h; tick(); });

// Decorative bougainvillea: scatter leaf + flower clusters along the branch (left side).
(function decorate() {
  const leaves = document.getElementById('leaves');
  const flowers = document.getElementById('flowers');
  const NS = 'http://www.w3.org/2000/svg';
  // [x, y, leafCount, flowerCount] cluster anchors roughly following the branch in the reference
  const clusters = [
    [28, 96, 5, 6], [66, 118, 5, 8], [104, 152, 4, 7], [52, 190, 5, 5],
    [92, 226, 5, 9], [132, 258, 4, 6], [74, 292, 5, 8], [122, 318, 4, 6],
    [168, 330, 3, 5], [150, 196, 3, 4]
  ];
  const rnd = (a, b) => a + Math.random() * (b - a);
  for (const [cx, cy, lc, fc] of clusters) {
    for (let i = 0; i < lc; i++) {
      const e = document.createElementNS(NS, 'ellipse');
      e.setAttribute('cx', cx + rnd(-20, 20)); e.setAttribute('cy', cy + rnd(-16, 16));
      e.setAttribute('rx', rnd(7, 12)); e.setAttribute('ry', rnd(3.5, 5.5));
      e.setAttribute('transform', `rotate(${rnd(-50, 50)} ${cx} ${cy})`);
      leaves.appendChild(e);
    }
    for (let i = 0; i < fc; i++) {
      const c = document.createElementNS(NS, 'circle');
      c.setAttribute('cx', cx + rnd(-22, 22)); c.setAttribute('cy', cy + rnd(-18, 18));
      c.setAttribute('r', rnd(5, 9));
      c.setAttribute('fill', ['#a4133c', '#c21847', '#8e0e35', '#d6336c'][Math.floor(Math.random() * 4)]);
      flowers.appendChild(c);
    }
  }
})();
