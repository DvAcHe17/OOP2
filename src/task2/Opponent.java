package task2;

enum Opponent {
    HUMAN("Игра вдвоем", null),
    EASY("Легкий бот", new EasyBot()),
    MEDIUM("Средний бот", new MediumBot()),
    HARD("Тяжелый бот", new HardBot());

    private final String name;
    final Bot bot;

    Opponent(String name, Bot bot) {
        this.name = name;
        this.bot = bot;
    }

    boolean isBotTurn(Game game) {
        return bot != null && game.currentPlayer() == 'O' && game.result() == Game.Result.PLAYING;
    }

    @Override
    public String toString() {
        return name;
    }
}
