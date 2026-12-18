package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 時計回りタイプ - 時計の文字盤のように番号が円周上に次々と現れます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeClockwise extends AbstractBingoPickAnimation {
	private final List<int[]> _displayed = new ArrayList<>(); // [num, angleIndex]
	private double _handAngle = 0;

	public BingoPickAnimationTypeByClaudeClockwise(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_displayed.clear();
		_handAngle = -Math.PI / 2;
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 180;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		_handAngle += Math.toRadians(2);
		// 一定間隔で番号を配置
		if (getUpdateCount() % 12 == 0) {
			int num = nums[(int)(Math.random() * nums.length)];
			_displayed.add(new int[]{num, getUpdateCount()});
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		int radius = Math.min(getWidth(), getHeight()) / 3;
		// 時計枠
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(1));
		g.drawOval(cx - radius - 10, cy - radius - 10, (radius + 10) * 2, (radius + 10) * 2);
		// 時計の針
		int hx = cx + (int)(radius * 0.85 * Math.cos(_handAngle));
		int hy = cy + (int)(radius * 0.85 * Math.sin(_handAngle));
		g.drawLine(cx, cy, hx, hy);
		// 配置された番号
		Font font = font().deriveFont((float) Math.max(16, font().getSize() * 0.35));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (int[] entry : _displayed) {
			double angle = Math.toRadians(entry[1] * 2) - Math.PI / 2;
			int x = cx + (int)(radius * Math.cos(angle));
			int y = cy + (int)(radius * Math.sin(angle));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(entry[0]));
			String text = String.valueOf(entry[0]);
			g.drawString(text, x - fm.stringWidth(text) / 2, y + fm.getAscent() / 4);
		}
		// 中央
		g.fillOval(cx - 6, cy - 6, 12, 12);
	}
}
