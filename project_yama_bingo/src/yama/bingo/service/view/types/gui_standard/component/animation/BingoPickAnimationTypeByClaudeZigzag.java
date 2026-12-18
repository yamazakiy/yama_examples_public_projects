package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 *
 * <pre>
 * ジグザグタイプ
 *
 * 番号が画面をジグザグに横切りながら、
 * 徐々に中央に収束します。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeZigzag extends AbstractBingoPickAnimation {
	/** 現在のx座標 */
	private double _x = 0;
	/** 現在のy座標 */
	private double _y = 0;
	/** x方向の速度 */
	private double _vx = 0;
	/** y方向の速度 */
	private double _vy = 0;
	/** 軌跡のx座標 */
	private int[] _trailX;
	/** 軌跡のy座標 */
	private int[] _trailY;
	/** 軌跡の番号 */
	private int[] _trailNum;
	/** 軌跡の書き込みインデックス */
	private int _trailIndex = 0;
	/** 軌跡の最大長 */
	private static final int TRAIL_MAX = 20;

	/**
	 * BingoPickAnimationTypeByClaudeZigzag を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeZigzag(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		_x = 0;
		_y = getHeight() / 2;
		_vx = 16;
		_vy = -12;
		_trailX = new int[TRAIL_MAX];
		_trailY = new int[TRAIL_MAX];
		_trailNum = new int[TRAIL_MAX];
		_trailIndex = 0;
	}

	/**
	 * アニメーションが終了している状態か判断します。
	 * @return boolean 判断結果 - アニメーションが終了している場合は true
	 */
	@Override
	protected boolean isAnimationFinished() {
		//
		return getUpdateCount() > 240;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		// 中央への引力
		double centerX = getWidth() / 2.0;
		double centerY = getHeight() / 2.0;
		double pullStrength = getUpdateCount() / 2400.0;
		//
		_vx += (centerX - _x) * pullStrength;
		_vy += (centerY - _y) * pullStrength;
		//
		_x += _vx;
		_y += _vy;
		// 壁で反射
		if (_x < 0) {
			_x = 0;
			_vx = Math.abs(_vx) * 0.9;
		} else if (_x > getWidth()) {
			_x = getWidth();
			_vx = -Math.abs(_vx) * 0.9;
		}
		if (_y < 0) {
			_y = 0;
			_vy = Math.abs(_vy) * 0.9;
		} else if (_y > getHeight()) {
			_y = getHeight();
			_vy = -Math.abs(_vy) * 0.9;
		}
		// 減速
		_vx *= 0.995;
		_vy *= 0.995;
		// 軌跡に記録
		if (getUpdateCount() % 3 == 0) {
			int idx = _trailIndex % TRAIL_MAX;
			_trailX[idx] = (int) _x;
			_trailY[idx] = (int) _y;
			_trailNum[idx] = nums[(int) (Math.random() * nums.length)];
			_trailIndex ++;
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		int[] nums = bingoNumberArrayAsInt();
		// 軌跡の描画
		int count = Math.min(_trailIndex, TRAIL_MAX);
		for (int i = 0; i < count; i ++) {
			int idx = (_trailIndex - 1 - i + TRAIL_MAX) % TRAIL_MAX;
			float scale = Math.max(0.3f, 1.0f - i / (float) TRAIL_MAX);
			Font font = font().deriveFont((float) (font().getSize() * scale));
			FontMetrics fm = getFontMetrics(font);
			//
			g.setFont(font);
			g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_trailNum[idx]));
			//
			g.drawString(String.valueOf(_trailNum[idx]), getX() + _trailX[idx] - fm.stringWidth(String.valueOf(_trailNum[idx])) / 2, getY() + _trailY[idx] + fm.getAscent() / 4);
		}
		// 現在位置の番号を大きく表示
		int num = nums[(int) (Math.random() * nums.length)];
		FontMetrics fm = getFontMetrics(font());
		g.setFont(font());
		g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(num));
		g.drawString(String.valueOf(num), getX() + (int) _x - fm.stringWidth(String.valueOf(num)) / 2, getY() + (int) _y + fm.getAscent() / 4);
	}
}
