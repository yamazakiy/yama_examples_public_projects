package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.AlphaComposite;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 反射タイプ - 番号が壁で反射するたびに残像を残し、軌跡が美しいパターンを描きます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeReflection extends AbstractBingoPickAnimation {
	private double _x, _y, _vx, _vy;
	private final List<int[]> _reflections = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeReflection(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_x = getWidth() / 4.0;
		_y = getHeight() / 4.0;
		_vx = 9;
		_vy = 7;
		_reflections.clear();
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		_x += _vx;
		_y += _vy;
		boolean reflected = false;
		if (_x < 30 || _x > getWidth() - 30) {
			_vx *= -1;
			_x = Math.max(30, Math.min(getWidth() - 30, _x));
			reflected = true;
		}
		if (_y < 30 || _y > getHeight() - 30) {
			_vy *= -1;
			_y = Math.max(30, Math.min(getHeight() - 30, _y));
			reflected = true;
		}
		// 反射地点に残像を追加
		if (reflected) {
			int num = nums[(int)(Math.random() * nums.length)];
			_reflections.add(new int[]{(int) _x, (int) _y, num, getUpdateCount()});
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		// 残像
		Font smallFont = font().deriveFont((float) Math.max(14, font().getSize() * 0.4));
		FontMetrics sfm = getFontMetrics(smallFont);
		g.setFont(smallFont);
		for (int[] ref : _reflections) {
			int age = getUpdateCount() - ref[3];
			float alpha = Math.max(0.05f, 1.0f - age / 200f);
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(ref[2]));
			String text = String.valueOf(ref[2]);
			g.drawString(text, getX() + ref[0] - sfm.stringWidth(text) / 2, getY() + ref[1] + sfm.getAscent() / 4);
			g.setComposite(dc);
		}
		// 現在位置
		int num = nums[(int)(Math.random() * nums.length)];
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		String text = String.valueOf(num);
		g.drawString(text, getX() + (int) _x - fm.stringWidth(text) / 2, getY() + (int) _y + fm.getAscent() / 4);
	}
}
