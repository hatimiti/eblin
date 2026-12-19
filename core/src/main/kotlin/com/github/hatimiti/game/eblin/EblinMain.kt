package com.github.hatimiti.game.eblin

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import kotlin.random.Random

// アイテムの種類
enum class ItemType {
    SPEED_UP,     // Paddleの速度がアップ
    SPEED_DOWN,   // Paddleの速度がダウン
    PADDLE_UP,    // Paddleの長さが伸びる
    PADDLE_DOWN,  // Paddleの長さが縮む
    BALL_UP,      // Ballが大きくなる
    BALL_DOWN     // Ballが小さくなる
}

class EblinMain : ApplicationAdapter() {
    private lateinit var batch: SpriteBatch
    private lateinit var ball: Ball
    private lateinit var paddle: Paddle
    private lateinit var blocks: Array<Block>
    private val items = mutableListOf<Item>()

    private lateinit var blockTexture: Texture
    private lateinit var paddleTexture: Texture
    private lateinit var ballTexture: Texture
    private lateinit var font: BitmapFont

    // アイテム種類ごとのテクスチャ
    private val itemTextures = mutableMapOf<ItemType, Texture>()

    private enum class GameState { PLAYING, GAMEOVER, CLEAR }
    private var currentState = GameState.PLAYING
    private val textLayout = GlyphLayout()

    // Block破壊時にアイテムが出現する確率
    private val dropRate = 0.3f
    // Paddleの速度変化量（px/秒）
    private val speedChangeAmount = 50f
    // Paddleの長さ変化量（px）
    private val paddleSizeChange = 30f
    // Ballの半径変化量（px）
    private val ballSizeChange = 5f

    override fun create() {
        batch = SpriteBatch()
        
        // ポップな BitmapFont を読み込む（assets/fonts/pop.fnt + pop.png）
        font = BitmapFont(Gdx.files.internal("fonts/pop.fnt"))

        blockTexture = Texture("images/block.png")
        paddleTexture = Texture("images/paddle.png")
        ballTexture = Texture("images/ball.png")

        itemTextures[ItemType.SPEED_UP] = Texture("images/item_speed_up.png")
        itemTextures[ItemType.SPEED_DOWN] = Texture("images/item_speed_down.png")
        itemTextures[ItemType.PADDLE_UP] = Texture("images/item_paddle_up.png")
        itemTextures[ItemType.PADDLE_DOWN] = Texture("images/item_paddle_down.png")
        itemTextures[ItemType.BALL_UP] = Texture("images/item_ball_up.png")
        itemTextures[ItemType.BALL_DOWN] = Texture("images/item_ball_down.png")

        initGame()
    }

    private fun initGame() {
        val screenWidth = Gdx.graphics.width.toFloat()
        val screenHeight = Gdx.graphics.height.toFloat()

        paddle = Paddle(screenWidth / 2, 20f, 150f, 20f, paddleTexture)
        ball = Ball(screenWidth / 2, 150f, 15f, ballTexture)
        items.clear()

        val rows = 5
        val cols = 8
        val blockWidth = ((screenWidth - 100f) / cols).toInt()
        val blockHeight = 30f

        blocks = Array(rows * cols) { i ->
            val row = i / cols
            val col = i % cols
            Block(col * blockWidth + 50f, (screenHeight - 1) - (row + 1) * blockHeight, blockWidth - 5f, blockHeight, blockTexture)
        }
        currentState = GameState.PLAYING
    }

    private fun resetGame() {
        ball.reset(paddle.x, paddle.y + 50)
        initGame()
    }

    override fun render() {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        batch.begin()
        if (currentState == GameState.PLAYING) {
            paddle.draw(batch)
            ball.draw(batch)
            for (item in items) {
                item.draw(batch)
            }
            for (block in blocks) {
                if (block.active) {
                    block.draw(batch)
                }
            }
        } else {
            // ゲームオーバー／ゲームクリア画面の描画
            val title = if (currentState == GameState.CLEAR) "GAME CLEAR" else "GAME OVER"
            textLayout.setText(font, title)
            font.draw(batch, title, Gdx.graphics.width / 2 - textLayout.width / 2f, Gdx.graphics.height / 2f)
            
            // リトライボタンの描画（Paddleのテクスチャをボタンとして再利用）
            val btnX = Gdx.graphics.width / 2 - 50f
            val btnY = Gdx.graphics.height / 2 - 50f
            batch.draw(paddleTexture, btnX, btnY, 100f, 40f)
            font.draw(batch, "RETRY", btnX + 25f, btnY + 10f)

            if (Gdx.input.justTouched()) {
                val touchX = Gdx.input.x
                val touchY = Gdx.input.y
                if (touchX >= btnX && touchX <= btnX + 100f && touchY >= btnY && touchY <= btnY + 40f) {
                    resetGame()
                }
            }
        }
        batch.end()

        if (currentState == GameState.PLAYING) {
            update()
        }
    }

    private fun update() {
        // 移動方向を判定し、デルタタイムベースで滑らかに加減速
        val left = Gdx.input.isKeyPressed(Input.Keys.LEFT)
        val right = Gdx.input.isKeyPressed(Input.Keys.RIGHT)
        paddle.moveDirection = when {
            left && !right -> -1
            right && !left -> 1
            else -> 0
        }
        paddle.update(Gdx.graphics.deltaTime.coerceAtMost(0.05f))

        paddle.x = paddle.x.coerceIn(paddle.width / 2, Gdx.graphics.width - paddle.width / 2)

        val brokenBlock = ball.update(paddle, blocks)
        // Blockを壊したとき、確率でアイテムを落としてくる（種類はランダム）
        if (brokenBlock != null && Random.nextFloat() < dropRate) {
            val type = ItemType.entries.random()
            items.add(Item(brokenBlock.x, brokenBlock.y, 24f, type, itemTextures.getValue(type)))
        }
        updateItems()

        // y軸の正の方向が上なので、下端（y=0）を越えた判定
        if (ball.y < 0) {
            currentState = GameState.GAMEOVER
        }

        // 全Blockを破壊したらゲームクリア
        if (currentState == GameState.PLAYING && blocks.none { it.active }) {
            currentState = GameState.CLEAR
        }
    }

    private fun updateItems() {
        val deltaTime = Gdx.graphics.deltaTime.coerceAtMost(0.05f)
        val iterator = items.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            item.update(deltaTime)

            // Paddleとの接触判定（拾い判定）
            val caught = item.y - item.size / 2 <= paddle.y + paddle.height &&
                item.y + item.size / 2 >= paddle.y &&
                item.x > paddle.x - paddle.width / 2 &&
                item.x < paddle.x + paddle.width / 2
            if (caught) {
                applyItem(item)
                iterator.remove()
            } else if (!item.active) {
                // 画面下端を越えたアイテムは削除
                iterator.remove()
            }
        }
    }

    // アイテム効果を適用する
    private fun applyItem(item: Item) {
        when (item.type) {
            ItemType.SPEED_UP -> paddle.changeMaxSpeed(speedChangeAmount)
            ItemType.SPEED_DOWN -> paddle.changeMaxSpeed(-speedChangeAmount)
            ItemType.PADDLE_UP -> paddle.resize(paddleSizeChange)
            ItemType.PADDLE_DOWN -> paddle.resize(-paddleSizeChange)
            ItemType.BALL_UP -> ball.grow(ballSizeChange)
            ItemType.BALL_DOWN -> ball.grow(-ballSizeChange)
        }
    }

    override fun dispose() {
        ballTexture.dispose()
        batch.dispose()
        blockTexture.dispose()
        paddleTexture.dispose()
        itemTextures.values.forEach { it.dispose() }
        font.dispose()
    }
}

class Ball(var x: Float, var y: Float, var radius: Float, val texture: Texture) {
    private val minRadius = 6f
    private val maxRadius = 40f

    private var dx = 1.2f
    private var dy = 1.2f // 最初は上方向（yを増やす方向）へ移動

    fun reset(x: Float, y: Float) {
        this.x = x
        this.y = y
        dx = 1.2f
        dy = 1.2f
    }

    // Ballの半径を変更する（min/maxの範囲内に丸められる）
    fun grow(amount: Float) {
        radius = (radius + amount).coerceIn(minRadius, maxRadius)
    }

    // 破壊したBlockを返す（壊さなかった場合はnull）
    fun update(paddle: Paddle, blocks: Array<Block>): Block? {
        x += dx
        y += dy

        if (x < radius || x > Gdx.graphics.width - radius) {
            dx *= -1
        }

        if (y > Gdx.graphics.height - radius) {
            dy *= -1
        }

        if (y < paddle.y + paddle.height && y > paddle.y - paddle.height &&
            x > paddle.x - paddle.width / 2 && x < paddle.x + paddle.width / 2) {
            if (dy < 0) {
                dy *= -1
                y = paddle.y + paddle.height + 1
            }
        }

        for (block in blocks) {
            if (block.active &&
                x > block.x - block.width / 2 && x < block.x + block.width / 2 &&
                y > block.y - block.height / 2 && y < block.y + block.height / 2) {
                dy *= -1
                block.active = false
                return block
            }
        }
        return null
    }

    fun draw(batch: SpriteBatch) {
        batch.draw(texture, x - radius, y - radius, radius * 2, radius * 2)
    }
}

class Paddle(var x: Float, var y: Float, var width: Float, val height: Float, val texture: Texture) {
    // 滑らかな移動のためのパラメータ（ピクセル・秒基準）
    private var maxSpeed = 600f        // 最高速度 px/秒（アイテムで変化）
    private val maxSpeedLimit = 1500f  // 最高速度の上限 px/秒
    private val minSpeed = 200f        // 最高速度の下限 px/秒
    private val acceleration = 5000f   // 加速度 px/秒^2
    private val deceleration = 3000f   // 減速度 px/秒^2
    private var velocity = 0f          // 現在の速度 px/秒
    var moveDirection = 0              // -1:左, 0:なし, 1:右

    // Paddleの長さの上下限
    private val minWidth = 60f
    private val maxWidth = 350f

    // アイテムによる速度の変化（上限・下限内有効）
    fun changeMaxSpeed(amount: Float) {
        maxSpeed = (maxSpeed + amount).coerceIn(minSpeed, maxSpeedLimit)
    }

    // アイテムによる長さの変化（上限・下限内有効）
    fun resize(amount: Float) {
        width = (width + amount).coerceIn(minWidth, maxWidth)
    }

    fun update(deltaTime: Float) {
        if (moveDirection != 0) {
            // 移動方向に応じて加速（最高速度で頭打ち）
            velocity += acceleration * deltaTime * moveDirection
            velocity = velocity.coerceIn(-maxSpeed, maxSpeed)
        } else {
            // キーを離したら徐々に減速
            val drop = deceleration * deltaTime
            velocity = when {
                velocity > 0f -> (velocity - drop).coerceAtLeast(0f)
                velocity < 0f -> (velocity + drop).coerceAtMost(0f)
                else -> 0f
            }
        }
        x += velocity * deltaTime
    }

    fun draw(batch: SpriteBatch) {
        batch.draw(texture, x - width / 2, y, width, height)
    }
}

class Block(var x: Float, var y: Float, val width: Float, val height: Float, val texture: Texture) {
    var active = true

    fun draw(batch: SpriteBatch) {
        batch.draw(texture, x - width / 2, y, width, height)
    }
}

class Item(var x: Float, var y: Float, val size: Float, val type: ItemType, val texture: Texture) {
    private val fallSpeed = 250f // 落下速度 px/秒
    var active = true

    fun update(deltaTime: Float) {
        y -= fallSpeed * deltaTime
        if (y < -size) {
            active = false
        }
    }

    fun draw(batch: SpriteBatch) {
        batch.draw(texture, x - size / 2, y - size / 2, size, size)
    }
}
