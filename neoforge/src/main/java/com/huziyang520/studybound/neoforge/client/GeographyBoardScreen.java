package com.huziyang520.studybound.neoforge.client;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.neoforge.net.C2SUnlock;
import com.huziyang520.studybound.neoforge.progress.GeographyProgress;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.screen.ApricityScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.Set;

/** The geography collection board: click a celestial cell to unlock it (or view the system). */
public class GeographyBoardScreen extends ApricityScreen {

    private long wiredGeneration = -1L;

    public GeographyBoardScreen() {
        super("screens/studybound/geography_board.html");
    }

    @Override
    protected void init() {
        super.init();
        StudyboundClient.currentBoard = this;
        wire();
    }

    @Override
    public void removed() {
        if (StudyboundClient.currentBoard == this) {
            StudyboundClient.currentBoard = null;
        }
        super.removed();
    }

    private void wire() {
        Document document = getLinkedDocument();
        if (document == null) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        Set<String> unlocked = GeographyProgress.get(player);
        for (GeographyNodes.Node node : GeographyNodes.ALL) {
            Element cell = document.getElementById("cell-" + node.id());
            if (cell != null) {
                cell.setAttribute("class", unlocked.contains(node.id()) ? "cell lit" : "cell");
            }
        }

        long generation = document.getRefreshGeneration();
        if (generation != wiredGeneration) {
            wiredGeneration = generation;
            for (GeographyNodes.Node node : GeographyNodes.ALL) {
                Element cell = document.getElementById("cell-" + node.id());
                if (cell != null) {
                    cell.addEventListener("click", event -> onCell(node.id()));
                }
            }
            Element openAll = document.getElementById("open-system");
            if (openAll != null) {
                openAll.addEventListener("click", event -> StudyboundClient.openSystem());
            }
        }

        Element hint = document.getElementById("hint");
        if (hint != null) {
            hint.setTextContent("放入知识碎片解锁天体；点击已解锁天体查看太阳系");
        }
    }

    private void onCell(String node) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (GeographyProgress.isUnlocked(player, node)) {
            StudyboundClient.openSystem();
        } else {
            ClientPacketDistributor.sendToServer(new C2SUnlock(node));
        }
    }

    public void refresh() {
        Minecraft.getInstance().execute(this::wire);
    }

    public void showHint(String message) {
        Document document = getLinkedDocument();
        if (document == null) {
            return;
        }
        Element hint = document.getElementById("hint");
        if (hint != null) {
            hint.setTextContent(message);
        }
    }
}
