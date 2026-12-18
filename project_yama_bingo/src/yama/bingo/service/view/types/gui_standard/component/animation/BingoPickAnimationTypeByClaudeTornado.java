package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;
import yama.bingo.service.view.types.gui_standard.component.animation.element.BingoNumberCircleObject;

/**
 * ビンゴ抽選アニメーションの実装です。
 * <pre>
 * 竜巻タイプ - 番号が竜巻のように下から上へ渦を巻きながら上昇します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeTornado extends AbstractBingoPickAnimation {
	private final List<BingoNumberCircleObject> _list = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeTornado(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		for (int i = 0; i < nums.length; i++) {
			BingoNumberCircleObject o = new BingoNumberCircleObject(nums[i]);
			o.setRadian(Math.toRadians(i * (360.0 / nums.length)));
			o.setY(getHeight() + (int)(Math.random() * 200));
			_list.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 300;
	}

	@Override
	protected void update() {
		for (int i = 0; i < _list.size(); i++) {
			BingoNumberCircleObject o = _list.get(i);
			o.addRadian(Math.toRadians(4.0 + i * 0.08));
			// 上昇
			double progress = getUpdateCount() / 300.0;
			double targetY = getHeight() / 2.0 - getHeight() * progress;
			o.setY((int)(o.getY() + (targetY - o.getY()) * 0.03));
			// 半径は高さに応じて変化（上ほど狭い）
			double heightRatio = (double)(getHeight() - o.getY()) / getHeight();
			double rx = getWidth() / 3.0 * Math.max(0.05, 1.0 - heightRatio);
			o.setX((int)(rx * Math.cos(o.getRadian())));
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		for (BingoNumberCircleObject o : _list) {
			if (o.getY() < getY() - 50 || o.getY() > getY() + getHeight() + 50) continue;
			Font font = font().deriveFont((float) Math.max(12, font().getSize() * 0.7));
			FontMetrics fm = getFontMetrics(font);
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), getX() + getWidth() / 2 + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + o.getY());
		}
	}
}
