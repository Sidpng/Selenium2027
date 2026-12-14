package com.ParaBank.reports;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.ParaBank.utils.ConfigReader;

/**
 * Records the browser window to an MP4 file with ffmpeg 8.1 or newer, which must be installed on the
 * computer (Windows only). Only the browser is recorded, not the rest of the screen. ffmpeg ends the
 * video by itself when the test closes the browser, so there is nothing to stop.
 */
public class VideoRecorder {

	private static final Map<String, String> PROGRAM_NAMES = Map.of(
			"chrome", "chrome.exe", "edge", "msedge.exe", "firefox", "firefox.exe");

	private static final List<Process> RECORDINGS = new ArrayList<>();

	/** A headless browser has no window to record. */
	public static boolean isEnabled() {
		return Boolean.parseBoolean(ConfigReader.get("video")) && !Boolean.parseBoolean(ConfigReader.get("headless"));
	}

	/** Starts recording and waits for the first frame, so the video does not miss the first steps. */
	public static void start(Path file) throws IOException, InterruptedException {
		Files.createDirectories(file.getParent());

		// Capture the ParaBank window at 15 frames a second, 1280 wide, and hold the last frame for 2 seconds
		String capture = "gfxcapture=window_exe='" + PROGRAM_NAMES.get(ConfigReader.get("browser").toLowerCase())
				+ "':window_title='ParaBank',hwdownload,format=bgra,fps=15,scale=1280:-2,"
				+ "tpad=stop_mode=clone:stop_duration=2,format=yuv420p";

		Process ffmpeg = new ProcessBuilder("ffmpeg", "-y", "-filter_complex", capture,
				"-c:v", "libx264", "-preset", "veryfast", "-movflags", "+faststart", file.toString())
				.redirectErrorStream(true)
				.redirectOutput(ProcessBuilder.Redirect.DISCARD)
				.start();
		RECORDINGS.add(ffmpeg);

		long giveUpAt = System.currentTimeMillis() + 5000;
		while (Files.notExists(file) || Files.size(file) == 0) {
			if (!ffmpeg.isAlive() || System.currentTimeMillis() > giveUpAt) {
				ffmpeg.destroyForcibly();
				throw new IOException("ffmpeg could not record the browser window");
			}
			Thread.sleep(50);
		}
	}

	/** Called once at the end of the run: gives ffmpeg time to finish writing the last video. */
	public static void waitUntilSaved() {
		try {
			for (Process ffmpeg : RECORDINGS) {
				if (!ffmpeg.waitFor(15, TimeUnit.SECONDS)) {
					ffmpeg.destroyForcibly();
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		RECORDINGS.clear();
	}
}
