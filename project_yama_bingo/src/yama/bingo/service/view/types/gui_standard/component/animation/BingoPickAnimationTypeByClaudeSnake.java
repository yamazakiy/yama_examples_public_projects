package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * スネークタイプ - 番号がヘビのように連なって画面を蛇行します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeSnake extends AbstractBingoPickAnimation {
	private static final int BODY_LENGTH = 20;
	private int[] _bodyX;
	private int[] _bodyY;
	private int[] _bodyNum;
	private double _headAngle = 0;

	public BingoPickAnimationTypeByClaudeSnake(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_bodyX = new int[BODY_LENGTH];
		_bodyY = new int[BODY_LENGTH];
		_bodyNum = new int[BODY_LENGTH];
		for (int i = 0; i < BODY_LENGTH; i++) {
			_bodyX[i] = getWidth() / 2;
			_bodyY[i] = getHeight() / 2;
			_bodyNum[i] = nums[(int)(Math.random() * nums.length)];
		}
		_headAngle = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 頭の方向を蛇行させる
		_headAngle += Math.sin(getUpdateCount() * 0.05) * 0.08;
		double speed = 6;
		// 体を後ろにシフト
		for (int i = BODY_LENGTH - 1; i > 0; i--) {
			_bodyX[i] = _bodyX[i - 1];
			_bodyY[i] = _bodyY[i - 1];
			_bodyNum[i] = _bodyNum[i - 1];
		}
		// 頭を進める
		_bodyX[0] += (int)(speed * Math.cos(_headAngle));
		_bodyY[0] += (int)(speed * Math.sin(_headAngle));
		_bodyNum[0] = nums[(int)(Math.random() * nums.length)];
		// 壁で反射
		if (_bodyX[0] < 30 || _bodyX[0] > getWidth() - 30) _headAngle = Math.PI - _headAngle;
		if (_bodyY[0] < 30 || _bodyY[0] > getHeight() - 30) _headAngle = -_headAngle;
		_bodyX[0] = Math.max(30, Math.min(getWidth() - 30, _bodyX[0]));
		_bodyY[0] = Math.max(30, Math.min(getHeight() - 30, _bodyY[0]));
	}

	@Override
	protected void draw(Graphics2D g) {
		for (int i = BODY_LENGTH - 1; i >= 0; i--) {
			float scale = 1.0f - i / (float) BODY_LENGTH * 0.7f;
			float fontSize = (float) Math.max(10, font().getSize() * scale * 0.8);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_bodyNum[i]));
			g.drawString(String.valueOf(_bodyNum[i]), getX() + _bodyX[i] - fm.stringWidth(String.valueOf(_bodyNum[i])) / 2, getY() + _bodyY[i] + fm.getAscent() / 4);
		}
	}
}
