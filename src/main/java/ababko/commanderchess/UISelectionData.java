package ababko.commanderchess;

import ababko.commanderchess.model.NodePos;

/**
 * Хранит состояние UI выделения: hover, selection, доступные ходы
 */

public class UISelectionData {
    private NodePos selectedPos;
    private NodePos hoverPos;
    private NodePos[] available;

    public UISelectionData() {

    }

    public NodePos getSelectedPos() {
        return selectedPos;
    }

    public NodePos[] getAvailable() {
        return available;
    }

    public void setSelectedPos(NodePos selected) {
        this.selectedPos = selected;
    }

    public void setAvailable(NodePos[] available) {
        this.available = available;
    }

    public NodePos getHoverPos() {
        return hoverPos;
    }

    public void setHoverPos(NodePos hoverPos) {
        this.hoverPos = hoverPos;
    }
}
