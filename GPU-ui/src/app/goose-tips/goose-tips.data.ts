export const GOOSE_TIPS: readonly string[] = [
  "99% of \u0336g\u0336a\u0336m\u0336b\u0336l\u0336e\u0336r\u0336s\u0336 investors quit before they hit it big!",
  "If you hold both long and short positions, you can't lose!",
  "HONK!",
  "We support tax evasion!",
  "The GOLDEN GOO$E has not paid its taxes since 2004.",
  "If you haven't caused a recession, you haven't tried hard enough.",
  "Having an eggsistential crisis? Try the [+Money] button!",
  "If you run out of money, just print more.",
  "Stop losses are for the weak. Let it go to zero. Make them liquidate you.",
  "You may delight your investment partners by throwing eggs at their portfolio.",
  "Losing money with GOLDEN GOO$E is rarer than goose teeth.",
  "We create eggsceptional profits for our geeseholders.",
  "Be not afraid of The Goose.",
  "Give the geese your portfolio. Now.",
  "Bacon is temporary, nest eggs are forever.",
  "Take a gander at our new features!",
  "The GOLDEN GOO$E is always on top.",
  "Have you tried selling subprime loans as AAA bonds?",
  "These jokes are pretty fowl, huh?",
  "Get eggscited about your revenue gains!"
];

export function randomGooseTip(): string {
  //return GOOSE_TIPS[Math.floor(Math.random() * GOOSE_TIPS.length)];
  return getRandomTip(GOOSE_TIPS);
}

export function getRandomTip(tips: readonly string[]): string {
  const randBuffer = new Uint32Array(1);
  const index = crypto.getRandomValues(randBuffer)[0] % tips.length;
  return tips[index];
}
