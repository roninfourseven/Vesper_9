public class Problem {
    private final String id;
    private final String obstacleNotice;
    private final String blockedMoveMessage;
    private final Direction gatedDirection;
    private final String requiredItemId;
    private final String solvedMessage;
    private final boolean finalGoal;
    private boolean solved;

    public Problem(
            String id,
            String obstacleNotice,
            String blockedMoveMessage,
            Direction gatedDirection,
            String requiredItemId,
            String solvedMessage,
            boolean finalGoal) {
        this.id = id;
        this.obstacleNotice = obstacleNotice;
        this.blockedMoveMessage = blockedMoveMessage;
        this.gatedDirection = gatedDirection;
        this.requiredItemId = requiredItemId;
        this.solvedMessage = solvedMessage;
        this.finalGoal = finalGoal;
        this.solved = false;
    }

    public String getId() {
        return id;
    }

    public String getObstacleNotice() {
        return obstacleNotice;
    }

    public String getBlockedMoveMessage() {
        return blockedMoveMessage;
    }

    public Direction getGatedDirection() {
        return gatedDirection;
    }

    public String getRequiredItemId() {
        return requiredItemId;
    }

    public String getSolvedMessage() {
        return solvedMessage;
    }

    public boolean isFinalGoal() {
        return finalGoal;
    }

    public boolean isSolved() {
        return solved;
    }

    public void markSolved() {
        this.solved = true;
    }

    public void setSolved(boolean solved) {
        this.solved = solved;
    }
}
