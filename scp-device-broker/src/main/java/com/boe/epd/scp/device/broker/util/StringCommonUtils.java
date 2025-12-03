package com.boe.epd.scp.device.broker.util;

import java.util.ArrayList;
import java.util.List;

public class StringCommonUtils {
	public static List<String> covertFilename2List(String filename) {
		return new ArrayList<>(List.of(filename.split("@")));
	}
}