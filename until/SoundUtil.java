package com.minesweeper.util;
import java.awt.Toolkit;
import javax.sound.sampled.*;
import javax.swing.*;
import java.io.File;
import java.net.URL;

public class SoundUtil {
    private static Clip backgroundMusic;
    private static boolean musicPlaying = true;

    public static void initBackgroundMusic(JButton musicButton) {
        try {
            // 尝试多个可能的路径
            File musicFile = new File("resources/bgm.wav");
            if (!musicFile.exists()) {
                musicFile = new File("bgm.wav");
            }
            if (!musicFile.exists()) {
                URL url = SoundUtil.class.getResource("/bgm.wav");
                if (url != null) {
                    AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                    backgroundMusic = AudioSystem.getClip();
                    backgroundMusic.open(audioIn);
                } else {
                    System.out.println("未找到背景音乐文件 (bgm.wav)，继续游戏");
                    musicPlaying = false;
                    if (musicButton != null) musicButton.setText("🔇");
                    return;
                }
            } else {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(musicFile);
                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(audioIn);
            }
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();

            // 设置音乐按钮事件
            if (musicButton != null) {
                musicButton.addActionListener(e -> toggleMusic(musicButton));
            }
        } catch (Exception e) {
            System.err.println("无法播放背景音乐: " + e.getMessage());
            musicPlaying = false;
            if (musicButton != null) musicButton.setText("🔇");
        }
    }

    public static void toggleMusic(JButton musicButton) {
        if (backgroundMusic == null) {
            initBackgroundMusic(musicButton);
            if (backgroundMusic == null) return;
        }
        if (musicPlaying) {
            backgroundMusic.stop();
            musicButton.setText("🔇");
        } else {
            backgroundMusic.start();
            musicButton.setText("🎵");
        }
        musicPlaying = !musicPlaying;
    }

    public static void playBeep() {
        Toolkit.getDefaultToolkit().beep();
    }
}