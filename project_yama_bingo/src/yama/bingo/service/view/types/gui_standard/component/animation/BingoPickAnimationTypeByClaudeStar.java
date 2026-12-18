package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 星形タイプ - 番号が回転する星形のパターンに配置されます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeStar extends AbstractBingoPickAnimation {
	private static final int POINTS = 5;
	private double _rotation = 0;

	public BingoPickAnimationTypeByClaudeStar(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_rotation = 0;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		_rotation += 1.5;
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		double outerR = Math.min(getWidth(), getHeight()) / 3.0;
		double innerR = outerR * 0.4;
		Font font = font().deriveFont((float) Math.max(16, font().getSize() * 0.4));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		// 星形の頂点に番号を配置
		for (int i = 0; i < POINTS * 2; i++) {
			double angle = Math.toRadians(_rotation + i * (360.0 / (POINTS * 2))) - Math.PI / 2;
			double r = (i % 2 == 0) ? outerR : innerR;
			int x = cx + (int)(r * Math.cos(angle));
			int y = cy + (int)(r * Math.sin(angle));
			int num = nums[(i + getUpdateCount() / 5) % nums.length];
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
			String text = String.valueOf(num);
			g.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 4);
			// 次の頂点への接続線
			int nextI = (i + 1) % (POINTS * 2);
			double nextAngle = Math.toRadians(_rotation + nextI * (360.0 / (POINTS * 2))) - Math.PI / 2;
			double nextR = (nextI % 2 == 0) ? outerR : innerR;
			int nx = cx + (int)(nextR * Math.cos(nextAngle));
			int ny = cy + (int)(nextR * Math.sin(nextAngle));
			g.drawLine(x, y, nx, ny);
		}
		// 中央のランダム番号
		int cnum = nums[(int)(Math.random() * nums.length)];
		g.setFont(font());
		FontMetrics cfm = getFontMetrics(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(cnum));
		g.drawString(String.valueOf(cnum), cx - cfm.stringWidth(String.valueOf(cnum)) / 2, cy + cfm.getAscent() / 4);
	}
}
