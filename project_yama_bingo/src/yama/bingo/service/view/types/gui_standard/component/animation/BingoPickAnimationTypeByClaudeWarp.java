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
 * ワープタイプ - スターウォーズのワープのように番号が奥から手前に飛んできます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeWarp extends AbstractBingoPickAnimation {
	private final List<BingoNumberScalingObject> _stars = new ArrayList<>();
	private double[] _angles;

	public BingoPickAnimationTypeByClaudeWarp(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_stars.clear();
		int count = 40;
		_angles = new double[count];
		for (int i = 0; i < count; i++) {
			BingoNumberScalingObject o = new BingoNumberScalingObject(nums[(int)(Math.random() * nums.length)]);
			_angles[i] = Math.random() * Math.PI * 2;
			o.setRatio(Math.random() * 2.0);
			_stars.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 180;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		for (int i = 0; i < _stars.size(); i++) {
			BingoNumberScalingObject o = _stars.get(i);
			double speed = 0.03 + o.getRatio() * 0.02;
			o.addRatio(speed);
			if (o.getRatio() > 3.0) {
				o.setRatio(0.01);
				_angles[i] = Math.random() * Math.PI * 2;
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		for (int i = 0; i < _stars.size(); i++) {
			BingoNumberScalingObject o = _stars.get(i);
			double scale = o.getRatio();
			if (scale < 0.05) continue;
			double dist = scale * 200;
			int x = cx + (int)(dist * Math.cos(_angles[i]));
			int y = cy + (int)(dist * Math.sin(_angles[i]));
			float fontSize = (float) Math.max(6, 8 + scale * 20);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			float alpha = Math.min(1.0f, (float) scale * 0.7f);
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			// 線（軌跡）
			int prevX = cx + (int)((dist - scale * 30) * Math.cos(_angles[i]));
			int prevY = cy + (int)((dist - scale * 30) * Math.sin(_angles[i]));
			g.drawLine(prevX, prevY, x, y);
			g.drawString(String.valueOf(o.getNum()), x - fm.stringWidth(String.valueOf(o.getNum())) / 2, y + fm.getAscent() / 4);
			g.setComposite(dc);
		}
	}
}
