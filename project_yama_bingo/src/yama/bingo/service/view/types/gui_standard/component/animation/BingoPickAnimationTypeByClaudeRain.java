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
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 雨タイプ - 番号が雨粒のように斜めに降り注ぎます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeRain extends AbstractBingoPickAnimation {
	private final List<BingoNumberObject> _drops = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeRain(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_drops.clear();
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 260;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 新しい雨粒を追加
		if (getUpdateCount() % 2 == 0) {
			BingoNumberObject o = new BingoNumberObject(nums[(int)(Math.random() * nums.length)]);
			o.setX((int)(Math.random() * getWidth()));
			o.setY(-30);
			o.setYV(4 + Math.random() * 6);
			o.setXV(2 + Math.random() * 2);
			_drops.add(o);
		}
		// 更新
		List<BingoNumberObject> remove = new ArrayList<>();
		for (BingoNumberObject o : _drops) {
			o.addY((int) o.getYV());
			o.addX((int) o.getXV());
			if (o.getY() > getHeight() + 30) remove.add(o);
		}
		_drops.removeAll(remove);
	}

	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float) Math.max(12, font().getSize() * 0.5));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (BingoNumberObject o : _drops) {
			float alpha = Math.max(0.3f, 1.0f - (float) o.getY() / getHeight());
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), getX() + o.getX(), getY() + o.getY());
			// 雨の軌跡
			g.drawLine(getX() + o.getX(), getY() + o.getY() + 5, getX() + o.getX() - 3, getY() + o.getY() + 20);
			g.setComposite(dc);
		}
	}
}
