package ru.optimus.optishop.renderer;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class SettingsComponent {
    private int x;
    private int y;
    private int width;
    private int height;

    public void update(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

}
