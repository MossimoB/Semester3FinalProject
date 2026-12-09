# StockSim — User Manual

**Week 14, File 4 of 7**

Everything a player needs, with no reference to the source code.

---

## Starting

Launch with `mvn clean javafx:run`.

A loading screen appears for a few seconds, drawing a simulated market line
across the bottom while the interface warms up, then fades into the main menu.

On the main menu, pick a difficulty and press **New Game**.


| Difficulty | Start | Target | Gain needed | Market |
|-----------|-------|--------|-------------|--------|
| Easy | $10,000 | $13,000 | +30% | Calmer (volatility × 0.75) |
| Normal | $10,000 | $15,000 | +50% | Standard |
| Hard | $10,000 | $20,000 | +100% | Wilder (volatility × 1.40) |

Hard is not just slower. The wilder market makes a +100% run genuinely
reachable — higher risk comes with higher reachable reward.

### Daily Challenge

**Daily Challenge** starts a game whose market is seeded from today's date, so
everyone who plays on the same day gets the same prices. Tomorrow brings a new
market. On the High Scores screen, tick **Today only** to see just today's runs.

---

## The dashboard

### Header

The clock reads `Day 4 / 10   11:00`. The market runs 09:00 to 16:00, so a day
is eight hours and the whole game is 80.

| Button | Does |
|--------|------|
| Play / Pause | Starts and stops time |
| 1x | Cycles speed: 1x → 2x → 4x → 10x → 1x |
| Portfolio | Your positions and trade history |
| Save | Writes the game to disk |
| Menu | Back to the main menu |

**Time stops when you leave the dashboard.** Reading your portfolio never costs
you simulated days.

### Money bar

| | Meaning |
|---|---|
| Cash | Money not invested |
| Portfolio | What your shares are worth right now |
| Total value | Cash + portfolio. **This is what you are scored on.** |
| Profit / loss | Total value minus what you started with |
| Target | What you need to reach. Total turns green when you do. |

### Market table

| Column | Meaning |
|--------|---------|
| Price | Current price per share |
| Change | Move in the last simulated hour |
| Overall | Move since day 1 |
| Owned | Shares you hold (– means none) |

Green is up, red is down, everywhere. The ▲ and ▼ arrows say the same thing as
the colour, so the table still reads correctly if you cannot distinguish red
from green.

Click any row to select that company.

### All companies

Underneath the table, every company's price chart is shown at once, in the same
order as the rows. Each is labelled with its symbol, current price, and overall
change, and drawn green if it is up over the run or red if it is down.

The selected company's chart is outlined in blue. **Clicking a chart selects
that company too**, so you can work from whichever half of the screen you
prefer.

This is the fastest way to compare companies. The large chart on the right shows
one at a time; this grid shows you which one has the shape you want.

### Selected company

The chart shows two lines: the **blue** actual price, and a **gold dashed**
8-hour average. When the price sits above its average it is trending up.

Eight statistics sit underneath. Hover any label for a one-sentence explanation,
or press **F1** for all of them at once.

The one worth watching is **MAX DROP** — the worst peak-to-trough fall so far.
It turns amber above 10% and red above 25%.

---

## Trading

1. Select a company
2. Type a quantity, or press **Max** for everything you can afford
3. Press **BUY** or **SELL**

The estimate updates as you type. Above it, a line tells you what you own and
what you can afford.

**Buying at the market price is value-neutral.** You swap $2,000 of cash for
$2,000 of shares. You have not made or lost anything until the price moves.

### Why a trade can be refused

| Message | Fix |
|---------|-----|
| Not enough cash | Lower the quantity, or press Max |
| You do not own that many shares | Check the Owned column |
| Enter a quantity of at least 1 | The box is empty or zero |

Nothing happens to your account on a refused trade.

### Selling at a loss asks first

Because a bad purchase can be undone by selling, but a panicked sale locks the
loss in permanently. It is the one action you cannot take back.

### Stop-loss and limit buy orders

Type a trigger price, then press **Stop-loss** or **Limit buy**. The quantity
comes from the quantity box. Both orders are checked at every tick and fill
when the price is at or below the trigger.

- **Stop-loss** sells your shares. Use a trigger just under the current price
  to cap a loss.
- **Limit buy** buys shares. Use a trigger under the current price to wait for
  a dip.

Pending orders sit in the small list under the buttons. Select one and press
**Cancel** to remove it. Every order is tried once and then removed, whether it
filled or was refused (for example, not enough cash).

**Pending orders are not saved.** Loading a game starts with an empty order book.

---

## News

Roughly five events happen per game. Some hit one company:

> *Regulators open a formal investigation into QuantumAI.  −9.4%*

Others hit everything at once:

> *A sell-off sweeps the market. Everything is down.  −5.1%*

Market-wide events are the reason spreading out feels safe and going all-in
feels terrifying. **A crash is the moment to buy — if you kept any cash.**

---

## The portfolio screen

Positions are listed **largest first**.

| Column | Meaning |
|--------|---------|
| Avg cost | Weighted average of what you paid |
| Cost basis | Shares × average cost |
| Value | Shares × current price |
| P / L | Value − cost basis |
| Return | P/L as a percentage of what you invested |
| Weight | What share of your whole account this is |

**Weight is the one to watch.** 95% in one company means one piece of bad news
ends your run.

Trade history is newest first. **Realised** shows what each sale actually made
or lost; purchases show a dash because buying realises nothing.

### Realised vs unrealised

- **Unrealised** — paper profit on shares you still hold. Changes every hour and
  can still evaporate.
- **Realised** — profit locked in by selling. Never changes again.

### Exporting your trades

Press **Export CSV** at the top of the portfolio screen to save every trade as
a spreadsheet file. The columns are Day, Hour, Type, Symbol, Shares, Price and
Total, with prices written using a dot.

---

## The results screen

Appears automatically at the closing bell on day 10.

The verdict has three outcomes:

| | Meaning |
|---|---|
| **TARGET REACHED** (green) | You hit the target |
| **CLOSE** (amber) | You made money but fell short |
| **TARGET MISSED** (red) | You finished down |

Below that, the chart shows your account across all ten days against two
reference lines: what you started with, and the target.

### The line that matters most

> *You returned +24.63% against a market that moved +27.76%. Buying every
> company on day one and doing nothing would have beaten you by 3.13 points.*

Making money is not the same as playing well. In a market that rose 28%, a 24%
return means you picked badly. **Beating the market is the real measure**, and
the high score table is sorted by it rather than by raw return.

### With hindsight

The **WITH HINDSIGHT** panel lists what each company returned if you had bought
it on day one and held to the end. The best one is in bold.

You also get achievements, including unflattering ones. **Paper Hands** means
you sold at a loss and it recovered above your selling price — the most useful
feedback the game gives, because it names the specific mistake.

---

## Saving

Press **Save** on the dashboard. It pauses first, then writes to
`~/.stocksim/savegame.json`.

**Load Game** on the main menu is greyed out unless a save exists. Loading
restores everything — prices, full history, chart, holdings, trades, clock
position — and always starts **paused**.

Finishing a game deletes the save. A finished run is not resumable.

---

## Settings

Changes apply to your **next** game, not the one in progress. Moving the target
after you have made decisions against it would not be fair.

The theme is the exception: tick **Use the light theme** and the whole window
switches straight away. The choice is not remembered after you close the app.

You can also delete your save and clear your high scores here. Both ask first.

---

## Keyboard

| Key | Action |
|-----|--------|
| `Space` | Play / pause |
| `S` | Cycle speed |
| `P` | Portfolio |
| `H` | High scores |
| `M` | Main menu |
| `Ctrl + S` | Save |
| `Esc` | Back one screen |
| `F1` | About |

Shortcuts are ignored while you are typing in a box, so a quantity containing
`5` does not change the clock speed.

---

## Three pieces of advice

1. **Keep cash.** A crash is only an opportunity if you can act on it.
2. **Watch the Weight column.** Concentration is how good runs end badly.
3. **Compare yourself to the market index**, at the bottom of the market table.
   Making 10% while it made 20% is a loss, whatever your balance says.
