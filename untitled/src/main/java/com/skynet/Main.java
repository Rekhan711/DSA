package com.skynet;

import com.skynet.presentation.ConsoleMenu;
import com.skynet.presentation.DemoData;

public class Main {

    public static void main(String[] args) {
        DemoData.Services services = DemoData.seed();
        new ConsoleMenu(services).run();
    }
}