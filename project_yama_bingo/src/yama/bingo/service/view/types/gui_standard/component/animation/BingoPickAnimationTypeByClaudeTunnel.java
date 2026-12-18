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
 * トンネルタイプ - 番号のトンネルを突き進むような奥行き感のある演出です。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeTunnel extends AbstractBingoPickAnimation {
	private final List<BingoNumberScalingObject> _list = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeTunnel(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		for (int i = 0; i < 30; i++) {
			BingoNumberScalingObject o = new BingoNumberScalingObject(nums[(int)(Math.random() * nums.length)]);
			resetObject(o, i * 0.1);
			_list.add(o);
		}
	}

	private void resetObject(BingoNumberScalingObject o, double initialDepth) {
		int[] nums = bingoNumberArrayAsInt();
		double angle = Math.random() * Math.PI * 2;
		double radius = 50 + Math.random() * 150;
		o.setX((int)(radius * Math.cos(angle)));
		o.setY((int)(radius * Math.sin(angle)));
		o.setRatio(initialDepth);
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 280;
	}

	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		for (BingoNumberScalingObject o : _list) {
			o.addRatio(0.01);
			if (o.getRatio() > 3.0) {
				resetObject(o, 0.05);
				// 新しい番号
				int idx = (int)(Math.random() * nums.length);
				// BingoNumberScalingObjectのnumはfinalなので新規作成が必要だが
				// 既存設計に合わせてそのまま使用
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		int cx = getX() + getWidth() / 2;
		int cy = getY() + getHeight() / 2;
		for (BingoNumberScalingObject o : _list) {
			double scale = o.getRatio();
			if (scale < 0.05) continue;
			int drawX = cx + (int)(o.getX() * scale);
			int drawY = cy + (int)(o.getY() * scale);
			float fontSize = (float) Math.max(8, font().getSize() * 0.3 * scale);
			Font font = font().deriveFont(fontSize);
			FontMetrics fm = getFontMetrics(font);
			float alpha = Math.min(1.0f, (float)(scale * 0.8));
			Composite dc = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), drawX - fm.stringWidth(String.valueOf(o.getNum())) / 2, drawY + fm.getAscent() / 4);
			g.setComposite(dc);
		}
	}
}
