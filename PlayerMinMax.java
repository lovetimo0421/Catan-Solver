import java.util.*;
/**
 * The PlayerMinMax utilizes the MinMax Algorithm to perform the method MakeMove.
 * The MinMax Algorithm calls on TreeUtils, ValueFunctions, and some other to operate
 */
public class PlayerMinMax extends Player {

    public static final int ALPHA_DEFAULT_DEPTH = 3;
    public static final int MAX_SEARCH_TIME_SECS = 20;

    private int depth;
    private boolean pruning;
    private double epsilon;
    public int randSeed;

    public Random random;

    public PlayerMinMax(int id, String tag, int randSeed, int depth, double epsilon, boolean pruning) {
        super(id, tag);
        this.randSeed = randSeed;
        random = new Random(randSeed);
        init(depth, epsilon, pruning);
    }

    public void init(int depth, double epsilon, boolean pruning) {
        this.depth = depth;
        this.epsilon = epsilon;
        this.pruning = pruning;
    }
    /**
     * recursively checks all possible combinations of actions
     * @param board
     * @param depth
     * @param alpha
     * @param beta
     * @param deadline
     * @param node
     * @return
     */
    public Tuple<Action, Double> alphaBetaAction(Board board, int depth, double alpha, double beta, long deadline,
                                             StateNode node) {

        if (depth == 0 || board.CheckWin(false) || System. nanoTime() >=  deadline) {
            double value = ValueFunctions.baseValueFunc(ValueFunctions.DEFAULT_WEIGHTS, board, board.currentPlayer);
            node.nodeValue = value;

            return new Tuple<> (null, value);
        }

        boolean maximizingPlayer = (board.currentPlayer == this);
        ArrayList<Action> actions = getActions(board);
        ArrayList<Tuple<Action, ArrayList<Tuple<Board, Double>>>> actionsOutcomes = TreeUtils.expandSpectrum(board, actions);

        if (maximizingPlayer) {
            Action bestAction = null;
            double bestValue = -Double.MAX_VALUE;

            for (Tuple<Action, ArrayList<Tuple<Board, Double>>> actionOutcome : actionsOutcomes) {
                ActionNode aNode = new ActionNode(actionOutcome.getFirstElement());
                double nodeValue = 0;

                for (Tuple<Board, Double> outcome : actionOutcome.getSecondElement()) {

                    StateNode outNode = new StateNode(outcome. getFirstElement().currentPlayer.id);


                    Tuple<Action, Double> result = alphaBetaAction(
                        outcome.getFirstElement(), depth - 1, alpha, beta, deadline, outNode
                    );

                    double value = result.getSecondElement();
                    nodeValue += outcome.getSecondElement() * value;

                    aNode.children.add(outNode);
                    aNode.probs.add(outcome.getSecondElement ());

                }


                aNode.nodeValue = nodeValue;
                node.children.add(aNode);

                if (nodeValue > bestValue) {
                    bestAction = actionOutcome. getFirstElement();
                    bestValue = nodeValue;
                }
                alpha = Math.max(alpha, bestValue);
                if (alpha >=  beta) {
                     break;
                }

            }

            node.nodeValue = bestValue;
            return new Tuple<> (bestAction, bestValue);
        } else {

            Action bestAction = null;
            double bestValue = Double.MAX_VALUE;

            for (Tuple<Action, ArrayList<Tuple<Board, Double>>> actionOutcome : actionsOutcomes) {
                ActionNode aNode = new ActionNode(actionOutcome.getFirstElement());
                double nodeValue = 0;

                for (Tuple<Board, Double> outcome : actionOutcome.getSecondElement()) {

                    StateNode outNode = new StateNode(outcome.getFirstElement().currentPlayer.id);


                    Tuple<Action, Double> result = alphaBetaAction(
                            outcome.getFirstElement(), depth
 - 1, alpha, beta, deadline, outNode
                    );

                    double value = result.getSecondElement();
                    nodeValue += outcome.getSecondElement () * value;

                    aNode.children.add(outNode);
                    aNode.probs.add(outcome.getSecondElement ());

                }


                aNode.nodeValue = nodeValue;
                node.children.add(aNode);

                if (nodeValue < bestValue) {
                    bestAction = actionOutcome. getFirstElement();
                    bestValue = nodeValue;
                }
                alpha = Math.max(alpha, bestValue);
                if (alpha <=  beta) {
                    break;
                }

            }

            node.nodeValue = bestValue;
            return new Tuple<> (bestAction, bestValue);

        }
    }

    public ArrayList<Action> getActions(Board board) {
        ArrayList<Action> actions = null;
        if (pruning) {
            actions = TreeUtils.listPrunedActions(board); // Not done yet
        } else {
            actions = new ArrayList<> (super. CheckPossibleMoves(board));
        }

        return actions;
    }

    @Override
    public void MakeMove(Board board) {

        ArrayList<Action> actions = getActions(board);

        if (actions.size() == 1) {
            Commit(actions.get(0), board);
        }

        if (epsilon !=  0 && random.nextInt(100) < epsilon * 100) {
            makeWRandomMove(board);
        }

        long start_t = System.nanoTime();
        //int stateId = actions.size();
        StateNode node = new StateNode(board.currentPlayer.id);
        long deadline = (long) (start_t + MAX_SEARCH_TIME_SECS * Math.floor(1e9));

        Tuple<Action, Double> resultAction = alphaBetaAction(board, ALPHA_DEFAULT_DEPTH, Double.MAX_VALUE, -Double. MAX_VALUE,
                deadline, node);

        if (resultAction.getFirstElement() == null) {
            makeWRandomMove(board);
        } else {
            Commit(resultAction.getFirstElement(), board);
        }

    }

    public void makeWRandomMove(Board board) {
        ArrayList<Action> actions = new ArrayList<> (super. CheckPossibleMoves(board));

        int meanInd = 0;

        int pass = 0;

        while ((pass !=  -1 || actions.size() > 1) && meanInd !=  -1) {

            double stdDev = actions.size() / 4.0;

            for (Action action : actions) {
                if (action.actionType == Action_Type. UpGradeCity) {
                    meanInd = actions.indexOf(action);
                    break;
                } else if (action.actionType == Action_Type. BuildSettlement) {
                    meanInd = actions.indexOf(action);
                    break;
                } else if (action.actionType == Action_Type. BuyDevelopmentCard) {
                    meanInd = actions.indexOf(action);
                    break;
                } else {
                    meanInd = -1;
                    break;
                }
            }

            if (meanInd == -1) {
                while(!actions.isEmpty()) {
                    int move = random.nextInt(actions.size ());

                    pass = super.Commit(actions.get(move), board);
                    actions.remove(move);

                    if (pass == -1) {
                        break;
                    }
                }
            } else {
                int chosenInd = (int) random.nextGaussian(meanInd, stdDev);

                while (chosenInd >=  actions.size() || chosenInd < 0) {
                    chosenInd = (int) random.nextGaussian(meanInd, stdDev);
                }

                pass = super.Commit(actions.get(chosenInd), board);
                actions.remove(chosenInd);
            }
        }
    }

    @Override
    public boolean Trade(boolean actuallyTrade) {
        HashMap<Resource_Type, Integer> canTradeDIct = findTradingOptions();
        if(canTradeDIct.isEmpty()){
            return false;
        }
        if(actuallyTrade){
            int rand = random.nextInt(canTradeDIct.keySet(). size());
            Resource_Type resOUT = null;
            int index = 0;
            for (Resource_Type type: canTradeDIct.keySet()) {
//                System.out.println("You can trade " + type);
                if(index == rand){
                    resOUT = type;
                    break;
                }
                index ++;
            }

            int randIN = random.nextInt(Resources. resourcesList.length);
            Resource_Type resIN = Resources.resourcesList[randIN];

            while(resIN == resOUT){
                randIN = random.nextInt(Resources. resourcesList.length);
                resIN = Resources.resourcesList[randIN];
            }
            for (int i = 0; i < canTradeDIct.get(resOUT); i ++) {
                resourcesAtHand.remove(resOUT);
            }
            resourcesAtHand.add(resIN);
            System.out.println("Traded "  + resIN + " for " + resOUT);
        }
        return true;
    }

    @Override
    public int makeInitialSettlement(Board board) {
        double maxSpotValue = 0;
        Spot lastAvailableSpot = null;
        Spot maxSpot = null;

        int[] resourceTotalProduction = new int[5]; //(Wood, Brick, Sheep, Wheat, Ore)
        for (int i = 0; i < board.hexes.size(); i++) {
            if(board.hexes.get(i).type == Hex_Type.Wood){
                resourceTotalProduction[0] += ValueFunctions. HEX_NUM_VALUE[board.hexes.get(i).diceNum];
            }
            if(board.hexes.get(i).type == Hex_Type.Brick){
                resourceTotalProduction[1] += ValueFunctions. HEX_NUM_VALUE[board.hexes.get(i).diceNum];
            }
            if(board.hexes.get(i).type == Hex_Type.Sheep){
                resourceTotalProduction[2] += ValueFunctions. HEX_NUM_VALUE[board.hexes.get(i).diceNum];
            }
            if(board.hexes.get(i).type == Hex_Type.Wheat){
                resourceTotalProduction[3] += ValueFunctions. HEX_NUM_VALUE[board.hexes.get(i).diceNum];
            }
            if(board.hexes.get(i).type == Hex_Type.Ore){
                resourceTotalProduction[4] += ValueFunctions. HEX_NUM_VALUE[board.hexes.get(i).diceNum];
            }
        }

        for (Spot spot : board.spots) {
            double spotValue = 0;
            if (!board.CreateSettlement(this, spot, false)) {
                continue;
            }
            for (Hex hex : spot.adjacentHexes) {
                if (hex.type == Hex_Type.Brick) {
                    spotValue += ValueFunctions.BRICK_VALUE_0 * ValueFunctions.HEX_NUM_VALUE[hex.diceNum]
                            * ((double)ValueFunctions. HEX_NUM_VALUE[hex.diceNum]/resourceTotalProduction[1]);
                } else if (hex.type == Hex_Type.Wood) {
                    spotValue += ValueFunctions.TREE_VALUE_0 * ValueFunctions.HEX_NUM_VALUE[hex.diceNum]
                            * ((double)ValueFunctions. HEX_NUM_VALUE[hex.diceNum]/resourceTotalProduction[0]);
                } else if (hex.type == Hex_Type.Sheep) {
                    spotValue += ValueFunctions.SHEEP_VALUE_0 * ValueFunctions.HEX_NUM_VALUE[hex.diceNum]
                            * ((double)ValueFunctions. HEX_NUM_VALUE[hex.diceNum]/resourceTotalProduction[2]);
                } else if (hex.type == Hex_Type.Wheat) {
                    spotValue += ValueFunctions.WHEAT_VALUE_0 * ValueFunctions.HEX_NUM_VALUE[hex.diceNum]
                            * ((double)ValueFunctions. HEX_NUM_VALUE[hex.diceNum]/resourceTotalProduction[3]);
                } else if (hex.type == Hex_Type.Ore) {
                    spotValue += ValueFunctions.ORE_VALUE_0* ValueFunctions.HEX_NUM_VALUE[hex.diceNum]
                            * ((double)ValueFunctions. HEX_NUM_VALUE[hex.diceNum]/resourceTotalProduction[4]);
                }
            }

            if(settlements.isEmpty()){
                HashSet<Hex_Type> types = new HashSet<> ();
                for (Hex hex: spot.adjacentHexes) {
                    types.add(hex.type);
                }
                spotValue += types.size() * 5;
            }else{
                HashSet<Hex_Type> types = new HashSet<> ();
                for (Hex hex: spot.adjacentHexes) {
                    types.add(hex.type);
                }
                for (Hex hex: this.settlements.get(0). spotLocated.adjacentHexes) {
                    types.add(hex.type);
                }
                if(types.size() == 5){
                    spotValue += 30;
                }else if(types.size() == 4 && !types.contains
(Hex_Type.Ore)){
                    //4 with out Ore
                    spotValue += 20;
                }else if(types.size() == 4 && (!types. contains(Hex_Type.Wood) || !types.contains(Hex_Type.Brick))){
                    //OWS but 4 resources
                    spotValue += 15;
                }
                else if(types.size() == 3 && (!types.contains (Hex_Type.Wood) || !types.contains(Hex_Type.Brick))){
                    //OWS but 3 resources
                    spotValue += 10;
                }
            }
            if (spotValue > maxSpotValue) {
                maxSpotValue = spotValue;
                maxSpot = spot;
            } else {
                lastAvailableSpot = spot;
            }
        }



        if (maxSpot == null) {
            maxSpot = lastAvailableSpot;
        }

        return maxSpot.id;
    }

    @Override
    public int makeInitialRoad(Board board, int spotNum) {

        List<Spot> availableSpots = board.spots.get(spotNum). adjacentSpots;

        // System.out.println(availableSpots.size() + " " + spotNum);
        int roadInd = random.nextInt(availableSpots.size());
        //System.out.println(roadInd);
//
//        while(board.CreateRoad(this, board.spots.get(spotNum), availableSpots.get(roadInd), false)) {
//            availableSpots.remove(roadInd);
//            roadInd = random.nextInt(availableSpots.size ());
//        }

        return availableSpots.get(roadInd).id;
    }

    @Override
    public void discardCards(int num) {
        for (int i = 0; i < num; i++) {
            if (!super.resourcesAtHand.isEmpty()) {
                super.resourcesAtHand.remove(random.nextInt(super.resourcesAtHand.size()));
            } else {
                break;
            }
        }
    }

    @Override
    public Hex placeKnight(Board board) {
        Hex hexToBlock = board.hexes.get(0);
        int maxBlockValue = 0;
        for (Hex hex: board.hexes) {
            if(hex == board.blockedHex) continue;
            boolean onlyOpponentBlocked = true;
            int numberOfOpponentSettlements = 0;
            for (Spot spot: hex.adjacentSpots) {
                if(spot.hasSettlement){
                    if(spot.settlement.playerOwned == this) onlyOpponentBlocked = false;
                    else{
                        if(spot.settlement.isCity) numberOfOpponentSettlements+= 2;
                        else numberOfOpponentSettlements ++;
                    }
                }
            }
            if(onlyOpponentBlocked){
                int blockValue = ValueFunctions.HEX_NUM_VALUE [hex.diceNum] * numberOfOpponentSettlements;
                if(blockValue > maxBlockValue){
                    maxBlockValue = blockValue;
                    hexToBlock = hex;
                }
            }
        }
        return hexToBlock;
    }
}
