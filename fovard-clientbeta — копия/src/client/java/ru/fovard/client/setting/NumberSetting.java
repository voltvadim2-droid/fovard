package ru.fovard.client.setting;

public class NumberSetting extends Setting {
	private final double min;
	private final double max;
	private final double step;
	private final String suffix;
	private double value;

	public NumberSetting(String name, double defaultValue, double min, double max, double step, String suffix) {
		super(name);
		this.min = min;
		this.max = max;
		this.step = step;
		this.suffix = suffix;
		setValue(defaultValue);
	}

	public double getValue() {
		return value;
	}

	public int getIntValue() {
		return (int) Math.round(value);
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double getStep() {
		return step;
	}

	public String getSuffix() {
		return suffix;
	}

	public void setValue(double raw) {
		double clamped = Math.max(min, Math.min(max, raw));
		if (step > 0) {
			clamped = Math.round(clamped / step) * step;
			clamped = Math.max(min, Math.min(max, clamped));
		}
		this.value = clamped;
	}
}
