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
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberScalingObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * バブルタイプ - 番号がシャボン玉のように揺れながらゆっくり浮き上がります。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeBubble extends AbstractBingoPickAnimation {
	private final List<BingoNumberScalingObject> _bubbles = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeBubble(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		_bubbles.clear();
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 新しい泡
		if (getUpdateCount() % 8 == 0) {
			BingoNumberScalingObject o = new BingoNumberScalingObject(nums[(int)(Math.random() * nums.length)]);
			o.setX((int)(Math.random() * getWidth()));
			o.setY(getHeight() + 20);
			o.setRatio(0.5 + Math.random() * 1.0); // サイズ
			_bubbles.add(o);
		}
		// 更新
		for (BingoNumberScalingObject o : _bubbles) {
			// 浮上
			o.addY((int)(-2 - o.getRatio()));
			// 横揺れ
			double sway = Math.sin(getUpdateCount() * 0.1 + o.getX() * 0.01) * 2;
			o.addX((int) sway);
		}
		_bubbles.removeIf(o -> o.getY() < -50);
	}

	@Override
	protected void draw(Graphics2D g) {
		for (BingoNumberScalingObject o : _bubbles) {
			double size = o.getRatio();
			float fontSize = (float) Math.max(10, font().getSize() * 0.3 * size);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			int bubbleR = (int)(30 * size);
			int x = getX() + o.getX();
			int y = getY() + o.getY();
			float alpha = Math.max(0.2f, 0.7f);
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			// 泡の輪郭
			g.drawOval(x - bubbleR, y - bubbleR, bubbleR * 2, bubbleR * 2);
			// 光沢
			g.drawArc(x - bubbleR + 5, y - bubbleR + 5, bubbleR, bubbleR / 2, 30, 120);
			// 番号
			g.setFont(font);
			g.drawString(String.valueOf(o.getNum()), x - fm.stringWidth(String.valueOf(o.getNum())) / 2, y + fm.getAscent() / 4);
			g.setComposite(dc);
		}
	}
}
