package tictac7x.charges.item.triggers;

public class OnChatMessageContainersEmptied extends OnChatMessage {
    public OnChatMessageContainersEmptied() {
        super("You empty all of your containers into the bank.");
        this.emptyStorage();
    }
}
