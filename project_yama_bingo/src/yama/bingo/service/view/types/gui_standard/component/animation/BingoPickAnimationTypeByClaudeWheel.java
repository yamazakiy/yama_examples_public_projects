package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * ホイールタイプ - ルーレットホイールのように番号が円盤上で回転し減速停止します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeWheel extends AbstractBingoPickAnimation {
	private double _rotation = 0;
	private double _speed = 12;
	private int[] _wheelNums;
	private static final int SEGMENT_COUNT = 16;

	public BingoPickAnimationTypeByClaudeWheel(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_rotation = 0;
		_speed = 12;
		_wheelNums = new int[SEGMENT_COUNT];
		for (int i = 0; i < SEGMENT_COUNT; i++) {
			_wheelNums[i] = nums[(int)(Math.random() * nums.length)];
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		_rotation += _speed;
		_speed *= 0.99;
		if (_speed < 0.2) _speed = 0.2;
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		int radius = Math.min(getWidth(), getHeight()) / 3;
		Font font = font().deriveFont((float) Math.max(16, font().getSize() * 0.3));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		// ホイール描画
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
		g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
		for (int i = 0; i < SEGMENT_COUNT; i++) {
			double angle = Math.toRadians(_rotation + i * (360.0 / SEGMENT_COUNT));
			int x = cx + (int)(radius * 0.75 * Math.cos(angle));
			int y = cy + (int)(radius * 0.75 * Math.sin(angle));
			// セグメント区切り線
			int lx = cx + (int)(radius * Math.cos(angle));
			int ly = cy + (int)(radius * Math.sin(angle));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_wheelNums[i]));
			g.drawLine(cx, cy, lx, ly);
			// 番号
			String text = String.valueOf(_wheelNums[i]);
			g.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 4);
		}
		// 上部のポインタ
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
		g.fillPolygon(new int[]{cx - 12, cx + 12, cx}, new int[]{cy - radius - 15, cy - radius - 15, cy - radius + 10}, 3);
	}
}
