package yama.bingo.service.view.types.gui_standard.component.animation;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import yama.bingo.service.view.types.gui_standard.component.BingoNumberExpression;

/**
 * ビンゴ抽選アニメーションの実装です。
 *
 * <pre>
 * マトリックスタイプ
 *
 * 番号が画面上部から雨のように降り注ぎます。
 * 列ごとに異なる速度で流れ落ちます。
 * </pre>
 */
public class BingoPickAnimationTypeByClaudeMatrix extends AbstractBingoPickAnimation {
	/** 列数 */
	private static final int COLUMNS = 12;
	/** 各列の現在のy位置 */
	private double[] _columnY;
	/** 各列の速度 */
	private double[] _columnSpeed;
	/** 各列の番号履歴 */
	private int[][] _columnNums;
	/** 各列の表示数 */
	private static final int TRAIL_LENGTH = 16;

	/**
	 * BingoPickAnimationTypeByClaudeMatrix を構築します。
	 * @param c 描画域コンポーネント
	 * @param font フォント
	 */
	public BingoPickAnimationTypeByClaudeMatrix(Component c, Font font) {
		super(c, font);
	}

	/**
	 * アニメーション状態を初期化します。
	 */
	@Override
	protected void initialize() {
		_columnY = new double[COLUMNS];
		_columnSpeed = new double[COLUMNS];
		_columnNums = new int[COLUMNS][TRAIL_LENGTH];
		//
		int[] nums = bingoNumberArrayAsInt();
		//
		for (int i = 0; i < COLUMNS; i ++) {
			_columnY[i] = -Math.random() * getHeight();
			_columnSpeed[i] = 3 + Math.random() * 6;
			for (int j = 0; j < TRAIL_LENGTH; j ++) {
				_columnNums[i][j] = nums[(int) (Math.random() * nums.length)];
			}
		}
	}

	/**
	 * アニメーションが終了している状態か判断します。
	 * @return boolean 判断結果 - アニメーションが終了している場合は true
	 */
	@Override
	protected boolean isAnimationFinished() {
		//
		return getUpdateCount() > 260;
	}

	/**
	 * アニメーション状態を更新します。
	 */
	@Override
	protected void update() {
		int[] nums = bingoNumberArrayAsInt();
		//
		for (int i = 0; i < COLUMNS; i ++) {
			_columnY[i] += _columnSpeed[i];
			// 画面外に出たらリセット
			if (_columnY[i] > getHeight() + TRAIL_LENGTH * 50) {
				_columnY[i] = -TRAIL_LENGTH * 50;
				_columnSpeed[i] = 3 + Math.random() * 6;
				for (int j = 0; j < TRAIL_LENGTH; j ++) {
					_columnNums[i][j] = nums[(int) (Math.random() * nums.length)];
				}
			}
			// 先頭の番号をランダムに更新
			if (getUpdateCount() % 3 == 0) {
				// 履歴をシフト
				for (int j = TRAIL_LENGTH - 1; j > 0; j --) {
					_columnNums[i][j] = _columnNums[i][j - 1];
				}
				_columnNums[i][0] = nums[(int) (Math.random() * nums.length)];
			}
		}
	}

	/**
	 * アニメーションを描画します。
	 */
	@Override
	protected void draw(Graphics2D g) {
		Font font = font().deriveFont((float) Math.max(font().getSize() * 0.6, 14));
		FontMetrics fm = getFontMetrics(font);
		g.setFont(font);
		//
		int colWidth = getWidth() / COLUMNS;
		int lineHeight = fm.getHeight() + 8;
		//
		for (int i = 0; i < COLUMNS; i ++) {
			for (int j = 0; j < TRAIL_LENGTH; j ++) {
				int y = (int) _columnY[i] - j * lineHeight;
				//
				if (y < getY() || y > getY() + getHeight()) {
					continue;
				}
				// 透明度: 先頭ほど明るい
				float alpha = Math.max(0.1f, 1.0f - j / (float) TRAIL_LENGTH);
				Composite defaultComposite = g.getComposite();
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
				//
				if (j == 0) {
					g.setColor(Color.WHITE);
				} else {
					g.setColor(BingoNumberExpression.getInstance().toBingoNumberColor(_columnNums[i][j]));
				}
				//
				int x = getX() + i * colWidth + colWidth / 2 - fm.stringWidth(String.valueOf(_columnNums[i][j])) / 2;
				g.drawString(String.valueOf(_columnNums[i][j]), x, y);
				//
				g.setComposite(defaultComposite);
			}
		}
	}
}
