param (
    [Parameter(Mandatory = $true, Position = 0)]
    [string]$FilePath,

    # パイプラインからの入力を受け取るためのパラメータ
    [Parameter(ValueFromPipeline = $true)]
    [object]$PipelineInput
)

process {
    # パイプラインから渡された文字列をすべて結合して取得
    $content = $PipelineInput | Out-String

    # 指定されたファイルに書き込み（上書き）
    $content | Set-Content -Path $FilePath -NoNewline
}