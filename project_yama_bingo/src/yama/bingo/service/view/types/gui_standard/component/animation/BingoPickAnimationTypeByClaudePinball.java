package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * ピンボールタイプ - 番号がバンパーに当たりながら跳ね回ります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudePinball extends AbstractBingoPickAnimation {
	private double _x, _y, _vx, _vy;
	private int[][] _bumpers;
	private static final int BUMPER_COUNT = 8;
	private static final int BUMPER_RADIUS = 50;

	public BingoPickAnimationTypeByClaudePinball(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_x = getWidth() / 2.0;
		_y = 50;
		_vx = 8;
		_vy = 5;
		_bumpers = new int[BUMPER_COUNT][2];
		for (int i = 0; i < BUMPER_COUNT; i++) {
			_bumpers[i][0] = (int)(getWidth() * 0.15 + Math.random() * getWidth() * 0.7);
			_bumpers[i][1] = (int)(getHeight() * 0.15 + Math.random() * getHeight() * 0.7);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		_x += _vx;
		_y += _vy;
		_vy += 0.15; // 重力
		// 壁反射
		if (_x < 0 || _x > getWidth()) { _vx *= -0.95; _x = Math.max(0, Math.min(getWidth(), _x)); }
		if (_y < 0 || _y > getHeight()) { _vy *= -0.85; _y = Math.max(0, Math.min(getHeight(), _y)); }
		// バンパー衝突
		for (int[] b : _bumpers) {
			double dx = _x - b[0], dy = _y - b[1];
			double dist = Math.sqrt(dx * dx + dy * dy);
			if (dist < BUMPER_RADIUS && dist > 0) {
				double nx = dx / dist, ny = dy / dist;
				_vx = nx * 12;
				_vy = ny * 12;
				_x = b[0] + nx * BUMPER_RADIUS;
				_y = b[1] + ny * BUMPER_RADIUS;
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		// バンパー描画
		for (int[] b : _bumpers) {
			int bn = nums[(b[0] + b[1]) % nums.length];
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(bn));
			g.drawOval(getX() + b[0] - BUMPER_RADIUS, getY() + b[1] - BUMPER_RADIUS, BUMPER_RADIUS * 2, BUMPER_RADIUS * 2);
			Font sf = font().deriveFont((float)(font().getSize() * 0.3));
			FontMetrics sfm = getFontMetrics(sf);
			g.setFont(sf);
			g.drawString(String.valueOf(bn), getX() + b[0] - sfm.stringWidth(String.valueOf(bn)) / 2, getY() + b[1] + sfm.getAscent() / 4);
		}
		// ボール(番号)
		int num = nums[(int)(Math.random() * nums.length)];
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(String.valueOf(num), getX() + (int)_x - fm.stringWidth(String.valueOf(num)) / 2, getY() + (int)_y + fm.getAscent() / 4);
	}
}
