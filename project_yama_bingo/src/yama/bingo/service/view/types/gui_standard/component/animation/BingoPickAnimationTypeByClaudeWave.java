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
 * 波タイプ
 *
 * 番号が波のように左右に流れながら上下に振動します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeWave extends AbstractBingoPickAnimation {
	/** オブジェクト情報 */
	private final List<BingoNumberObject> _list = new ArrayList<>();

	/**
	 * BingoPickAnimationTypeByClaudeWave を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeWave(Component c, Font font) {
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
			BingoNumberObject o = new BingoNumberObject(nums[i]);
			// 横方向に等間隔で配置
			o.setX(i * (getWidth() / nums.length));
			o.setY(getHeight() / 2);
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
		return getUpdateCount() > 280;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		//
		for (int i = 0; i < _list.size(); i ++) {
			BingoNumberObject o = _list.get(i);
			// 波のy座標: 振幅が徐々に収まる
			double amplitude = getHeight() / 3.0 * Math.max(0, 1.0 - getUpdateCount() / 280.0);
			double phase = Math.toRadians(getUpdateCount() * 4.0 - i * 30);
			int y = getHeight() / 2 + (int) (amplitude * Math.sin(phase));
			o.setY(y);
			// x座標は中央に向かって収束
			double targetX = getWidth() / 2;
			double currentX = o.getX();
			o.setX((int) (currentX + (targetX - currentX) * 0.02));
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		//
		for (BingoNumberObject o : _list) {
			Font font = font().deriveFont((float) Math.max(font().getSize() * 0.5, 12));
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(o.getNum()));
			//
			g.drawString(String.valueOf(o.getNum()), getX() + (int) o.getX() - fm.stringWidth(String.valueOf(o.getNum())) / 2, getY() + (int) o.getY() + fm.getAscent() / 4);
		}
	}
}
