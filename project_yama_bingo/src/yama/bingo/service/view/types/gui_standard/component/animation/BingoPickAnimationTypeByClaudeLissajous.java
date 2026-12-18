package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * リサジュータイプ - リサジュー曲線の軌跡に沿って番号が移動します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeLissajous extends AbstractBingoPickAnimation {
	private static final int TRAIL = 30;
	private int[] _trailX;
	private int[] _trailY;
	private int[] _trailNum;
	private int _trailIdx = 0;

	public BingoPickAnimationTypeByClaudeLissajous(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_trailX = new int[TRAIL];
		_trailY = new int[TRAIL];
		_trailNum = new int[TRAIL];
		_trailIdx = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		double t = getUpdateCount() * 0.04;
		double ax = getWidth() / 3.0;
		double ay = getHeight() / 3.0;
		// リサジュー曲線 (3:2比率)
		double x = ax * Math.sin(3 * t + Math.PI / 4);
		double y = ay * Math.sin(2 * t);
		int idx = _trailIdx % TRAIL;
		_trailX[idx] = (int) x;
		_trailY[idx] = (int) y;
		_trailNum[idx] = nums[(int)(Math.random() * nums.length)];
		_trailIdx++;
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		int count = Math.min(_trailIdx, TRAIL);
		for (int i = 0; i < count; i++) {
			int idx = (_trailIdx - 1 - i + TRAIL) % TRAIL;
			float scale = 1.0f - i / (float) TRAIL;
			float fontSize = (float) Math.max(10, font().getSize() * scale * 0.8);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_trailNum[idx]));
			String text = String.valueOf(_trailNum[idx]);
			g.drawString(text, cx + _trailX[idx] - fm.stringWidth(text) / 2, cy + _trailY[idx] + fm.getAscent() / 4);
		}
	}
}
