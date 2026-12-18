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
 *
 * <pre>
 * 花火タイプ
 *
 * 番号が中央から花火のように放射状に広がり、重力で落下します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeFirework extends AbstractBingoPickAnimation {
	/** オブジェクト情報 */
	private final List<BingoNumberObject> _list = new ArrayList<>();
	/** 花火の発射タイミング */
	private int _launchPhase = 0;

	/**
	 * BingoPickAnimationTypeByClaudeFirework を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeFirework(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		//
		_list.clear();
		_launchPhase = 0;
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
		int[] nums = bingoNumberArrayAsInt();
		// 一定間隔で新しい花火を打ち上げ
		if (getUpdateCount() % 40 == 0 && _launchPhase < 5) {
			_launchPhase ++;
			int count = Math.min(15, nums.length);
			for (int i = 0; i < count; i ++) {
				int num = nums[(int) (Math.random() * nums.length)];
				BingoNumberObject o = new BingoNumberObject(num);
				// 中央からの角度
				double angle = Math.toRadians(i * (360.0 / count) + Math.random() * 20);
				double speed = 8 + Math.random() * 12;
				o.setXV(speed * Math.cos(angle));
				o.setYV(speed * Math.sin(angle));
				o.setX(getWidth() / 2);
				o.setY(getHeight() / 2);
				_list.add(o);
			}
		}
		// 位置更新
		for (BingoNumberObject o : _list) {
			o.addX((int) o.getXV());
			o.addY((int) o.getYV());
			// 重力
			o.addYV(0.3);
			// 減速
			o.setXV(o.getXV() * 0.98);
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		//
		for (BingoNumberObject o : _list) {
			Font font = font().deriveFont((float) Math.max(font().getSize() * 0.6, 12));
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			//
			g.drawString(String.valueOf(o.getNum()), getX() + (int) o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + (int) o.getY());
		}
	}
}
