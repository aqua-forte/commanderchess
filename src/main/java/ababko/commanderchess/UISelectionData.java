package ababko.commanderchess;

import ababko.commanderchess.model.NodePos;

/**
 * Хранит состояние UI выделения: hover, selection, доступные ходы
 */

public class UISelectionData {
    private NodePos _selectedPos;
    private NodePos _hoverPos;
    private NodePos[] _available;

    public UISelectionData() {

    }

    public NodePos getSelectedPos() {
        return _selectedPos;
    }

    public NodePos[] getAvailable() {
        return _available;
    }

    public void setSelectedPos(NodePos selected) {
        _selectedPos = selected;
    }

    public void setAvailable(NodePos[] available) {
        _available = available;
    }

    public NodePos getHoverPos() {
        return _hoverPos;
    }

    public void setHoverPos(NodePos hoverPos) {
        _hoverPos = hoverPos;
    }
}
