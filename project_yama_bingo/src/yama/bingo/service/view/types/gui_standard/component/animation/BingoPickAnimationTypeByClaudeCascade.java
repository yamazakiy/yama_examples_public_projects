package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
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
 * カスケードタイプ - 番号が滝のように上から段差をつけて流れ落ちます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeCascade extends AbstractBingoPickAnimation {
	private final List<BingoNumberObject> _list = new ArrayList<>();

	public BingoPickAnimationTypeByClaudeCascade(Component c, Font font) {
		super(c, font);
	}

	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		_list.clear();
		for (int i = 0; i < nums.length; i++) {
			BingoNumberObject o = new BingoNumberObject(nums[i]);
			int col = i % 8;
			o.setX(col * (getWidth() / 8) + getWidth() / 16);
			o.setY(-50 - (int)(Math.random() * getHeight()));
			o.setYV(3 + Math.random() * 4);
			_list.add(o);
		}
	}

	@Override
	protected boolean isAnimationFinished() {
		return getUpdateCount() > 240;
	}

	@Override
	protected void update() {
		for (BingoNumberObject o : _list) {
			o.addY((int) o.getYV());
			// 段差で跳ねる
			int step1 = getHeight() / 3;
			int step2 = getHeight() * 2 / 3;
			if (o.getY() > step1 && o.getY() < step1 + 10) {
				o.addX(20);
				o.setYV(o.getYV() * 0.8);
			}
			if (o.getY() > step2 && o.getY() < step2 + 10) {
				o.addX(-20);
				o.setYV(o.getYV() * 0.8);
			}
			// 画面外に出たら上からリセット
			if (o.getY() > getHeight() + 50) {
				o.setY(-50);
				o.setYV(3 + Math.random() * 4);
			}
		}
	}

	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float) Math.max(12, font().getSize() * 0.6));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		for (BingoNumberObject o : _list) {
			if (o.getY() < 0 || o.getY() > getHeight()) continue;
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			g.drawString(String.valueOf(o.getNum()), getX() + o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + o.getY());
		}
	}
}
