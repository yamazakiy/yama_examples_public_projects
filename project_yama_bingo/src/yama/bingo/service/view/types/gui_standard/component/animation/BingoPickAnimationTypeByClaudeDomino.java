package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * ドミノタイプ - 番号が左から右へドミノ倒しのように次々と倒れていきます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeDomino extends AbstractBingoPickAnimation {
	private static final int DOMINO_COUNT = 15;
	private double[] _tiltAngle;
	private int[] _dominoNums;

	public BingoPickAnimationTypeByClaudeDomino(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_tiltAngle = new double[DOMINO_COUNT];
		_dominoNums = new int[DOMINO_COUNT];
		for (int i = 0; i < DOMINO_COUNT; i++) {
			_tiltAngle[i] = 0;
			_dominoNums[i] = nums[(int)(Math.random() * nums.length)];
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 200;
	}

	@Override
	protected void update() {
		for (int i = 0; i < DOMINO_COUNT; i++) {
			int triggerFrame = i * 12;
			if (getUpdateCount() > triggerFrame && _tiltAngle[i] < Math.PI / 2) {
				double speed = 0.04 + (getUpdateCount() - triggerFrame) * 0.002;
				_tiltAngle[i] = Math.min(Math.PI / 2, _tiltAngle[i] + speed);
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int spacing = getWidth() / (DOMINO_COUNT + 1);
		Font font = font().deriveFont((float) Math.max(16, font().getSize() * 0.35));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int i = 0; i < DOMINO_COUNT; i++) {
			int baseX = getX() + spacing * (i + 1);
			int baseY = getY() + getHeight() / 2 + 100;
			double angle = _tiltAngle[i];
			// ドミノの高さ
			int dominoH = 200;
			int dominoW = 60;
			// 倒れる表現: 上端の位置を角度で計算
			int topX = baseX + (int)(dominoH * Math.sin(angle));
			int topY = baseY - (int)(dominoH * Math.cos(angle));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_dominoNums[i]));
			g.drawLine(baseX, baseY, topX, topY);
			g.drawRect(topX - dominoW / 2, topY - 10, dominoW, 20);
			// 番号
			String text = String.valueOf(_dominoNums[i]);
			g.drawString(text, topX - fm.stringWidth(text) / 2, topY + fm.getAscent() / 4);
		}
	}
}
