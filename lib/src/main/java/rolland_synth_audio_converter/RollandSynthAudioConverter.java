package rolland_synth_audio_converter;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

import javax.swing.*;

import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Frame;

public class RollandSynthAudioConverter {

    private JFrame frame;
    private JTextField inputField;
    private JTextField outputField;

    public RollandSynthAudioConverter() {
        frame = new JFrame("MP4 → WAV 변환기 (롤랜드 전용)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 200);
        frame.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 입력 파일
        gbc.gridx = 0; gbc.gridy = 0;
        frame.add(new JLabel("입력 파일:"), gbc);

        inputField = new JTextField();
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        frame.add(inputField, gbc);

        JButton inputButton = new JButton("찾기");
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        inputButton.addActionListener(e -> selectInputFile());
        frame.add(inputButton, gbc);
        
        // 출력 파일
        gbc.gridx = 0; gbc.gridy = 1;
        frame.add(new JLabel("출력 파일:"), gbc);

        outputField = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        frame.add(outputField, gbc);

        JButton outputButton = new JButton("저장 위치 선택");
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0;
        outputButton.addActionListener(e -> selectOutputFile());
        frame.add(outputButton, gbc);

        // 변환 버튼
        JButton convertButton = new JButton("변환 시작");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        convertButton.addActionListener(e -> convert());
        frame.add(convertButton, gbc);
        
        // 하단 제작자/버전 정보
        JLabel infoLabel = new JLabel("※ Made by Dracos-33-Guitar (this version is 0.1)");
        gbc.gridx = 2; // 오른쪽 끝
        gbc.gridy = 3; // 기존 컴포넌트 아래
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.SOUTHEAST; // 우측 하단 정렬
        gbc.fill = GridBagConstraints.NONE;
        frame.add(infoLabel, gbc);
        
        frame.setVisible(true);
    }

    private void selectInputFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Audio/Video files", "mp3", "mp4", "wav", "mov", "mkv"));
        int result = chooser.showOpenDialog(frame);
        if(result == JFileChooser.APPROVE_OPTION) {
            inputField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void selectOutputFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("WAV 파일 저장");

        // 필터 추가 (wav 파일만)
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("WAV files", "wav"));

        // 기본 파일명 설정
        chooser.setSelectedFile(new File("output.wav"));

        int result = chooser.showSaveDialog(frame);
        if(result == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            String path = selected.getAbsolutePath();

            // 확장자가 없으면 자동으로 .wav 추가
            if (!path.toLowerCase().endsWith(".wav")) {
                path += ".wav";
            }

            outputField.setText(path);
        }
    }
    
    private void convert() {
        String inputPath = inputField.getText();
        String outputPath = outputField.getText();

        if(inputPath.isEmpty() || outputPath.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "입력 파일과 출력 파일을 선택하세요.", "경고", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(inputPath)) {
            grabber.start();

            // FFmpeg 옵션 그대로 적용
            try (FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(outputPath, 2)) { // -ac 2
                recorder.setSampleRate(44100); // -ar 44100
                recorder.setAudioCodec(avcodec.AV_CODEC_ID_PCM_S16LE); // -acodec pcm_s16le
                recorder.setFormat("wav");
                recorder.start();

                Frame frame;
                while ((frame = grabber.grabSamples()) != null) {
                    recorder.recordSamples(frame.samples);
                }

                recorder.stop();
            }

            grabber.stop();

            JOptionPane.showMessageDialog(frame, "변환 완료: " + outputPath, "완료", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "변환 중 오류 발생:\n" + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RollandSynthAudioConverter::new);
    }
}

