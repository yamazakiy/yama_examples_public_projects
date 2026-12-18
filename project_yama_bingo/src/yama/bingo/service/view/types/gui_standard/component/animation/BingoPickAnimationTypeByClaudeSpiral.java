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
 *
 * <pre>
 * 螺旋タイプ
 *
 * 番号が外側から螺旋を描きながら中央に収束します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeSpiral extends AbstractBingoPickAnimation {
	/** オブジェクト情報 */
	private final List<BingoNumberCircleObject> _list = new ArrayList<>();

	/**
	 * BingoPickAnimationTypeByClaudeSpiral を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeSpiral(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		int[] nums = bingoNumberArrayAsInt();
		//
		_list.clear();
		//
		for (int i = 0; i < nums.length; i ++) {
			BingoNumberCircleObject o = new BingoNumberCircleObject(nums[i]);
			o.setRadian(Math.toRadians(i * (360.0 / nums.length)));
			o.setRadiusX(getWidth() / 2);
			o.setRadiusY(getHeight() / 2);
			_list.add(o);
		}
	}

	/**
	 * アニメーションが終了している状態か判断します。
	 * @return boolean 判断結果 - アニメーションが終了している場合は true
	 */
	@Override
	protected boolean isAnimationFinished() {
		//
		return getUpdateCount() > 300;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		//
		for (int i = 0; i < _list.size(); i ++) {
			BingoNumberCircleObject o = _list.get(i);
			// ラジアンを回転
			o.addRadian(Math.toRadians(3.0 + i * 0.05));
			// 半径を徐々に縮小
			double shrinkRate = 1.0 - (getUpdateCount() / 300.0) * 0.95;
			double rx = getWidth() / 2 * shrinkRate;
			double ry = getHeight() / 2 * shrinkRate;
			//
			double x = rx * Math.cos(o.getRadian());
			double y = ry * Math.sin(o.getRadian());
			//
			o.setX((int) x);
			o.setY((int) y);
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		//
		for (BingoNumberCircleObject o : _list) {
			Font font = font().deriveFont((float) Math.max(font().getSize() * 0.6, 12));
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			//
			g.drawString(String.valueOf(o.getNum()), cx() + (int) o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, cy() + (int) o.getY() + fm.getAscent() / 4);
		}
	}

	/**
	 * 円の中心 x 座標です。
	 * @return int 円の中心 x 座標
	 */
	private int cx() {
		//
		return getX() + getWidth() / 2;
	}

	/**
	 * 円の中心 y 座標です。
	 * @return int 円の中心 y 座標
	 */
	private int cy() {
		//
		return getY() + getHeight() / 2;
	}
}
