package net.ornithemc.osl.core.api.json;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;

import org.apache.commons.lang3.StringUtils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;

public final class Json {

	public static boolean hasString(JsonObject json, String key) {
		return hasJsonPrimitive(json, key) && json.getAsJsonPrimitive(key).isString();
	}

	public static boolean isString(JsonElement element) {
		return element.isJsonPrimitive() && element.getAsJsonPrimitive().isString();
	}

	public static boolean hasNumber(JsonObject json, String key) {
		return hasJsonPrimitive(json, key) && json.getAsJsonPrimitive(key).isNumber();
	}

	public static boolean isNumber(JsonElement element) {
		return element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
	}

	public static boolean hasBoolean(JsonObject json, String key) {
		return hasJsonPrimitive(json, key) && json.getAsJsonPrimitive(key).isBoolean();
	}

	public static boolean isBoolean(JsonElement element) {
		return element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean();
	}

	public static boolean hasJsonArray(JsonObject json, String key) {
		return hasElement(json, key) && json.get(key).isJsonArray();
	}

	public static boolean hasJsonPrimitive(JsonObject json, String key) {
		return hasElement(json, key) && json.get(key).isJsonPrimitive();
	}

	public static boolean hasElement(JsonObject json, String key) {
		return json != null && json.get(key) != null;
	}

	public static String asString(JsonElement element, String key) {
		if (element.isJsonPrimitive()) {
			return element.getAsString();
		} else {
			throw new JsonSyntaxException("Expected " + key + " to be a string, was " + getType(element));
		}
	}

	public static String getString(JsonObject json, String key) {
		if (json.has(key)) {
			return asString(json.get(key), key);
		} else {
			throw new JsonSyntaxException("Missing " + key + ", expected to find a string");
		}
	}

	public static String getStringOrDefault(JsonObject json, String key, String defaultValue) {
		return json.has(key) ? asString(json.get(key), key) : defaultValue;
	}

	public static boolean asBoolean(JsonElement element, String key) {
		if (element.isJsonPrimitive()) {
			return element.getAsBoolean();
		} else {
			throw new JsonSyntaxException("Expected " + key + " to be a Boolean, was " + getType(element));
		}
	}

	public static boolean getBoolean(JsonObject json, String key) {
		if (json.has(key)) {
			return asBoolean(json.get(key), key);
		} else {
			throw new JsonSyntaxException("Missing " + key + ", expected to find a Boolean");
		}
	}

	public static boolean getBooleanOrDefault(JsonObject json, String key, boolean defaultValue) {
		return json.has(key) ? asBoolean(json.get(key), key) : defaultValue;
	}

	public static float asFloat(JsonElement element, String key) {
		if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			return element.getAsFloat();
		} else {
			throw new JsonSyntaxException("Expected " + key + " to be a Float, was " + getType(element));
		}
	}

	public static float getFloat(JsonObject json, String key) {
		if (json.has(key)) {
			return asFloat(json.get(key), key);
		} else {
			throw new JsonSyntaxException("Missing " + key + ", expected to find a Float");
		}
	}

	public static float getFloatOrDefault(JsonObject json, String key, float defaultValue) {
		return json.has(key) ? asFloat(json.get(key), key) : defaultValue;
	}

	public static int asInteger(JsonElement element, String key) {
		if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			return element.getAsInt();
		} else {
			throw new JsonSyntaxException("Expected " + key + " to be a Int, was " + getType(element));
		}
	}

	public static int getInteger(JsonObject json, String key) {
		if (json.has(key)) {
			return asInteger(json.get(key), key);
		} else {
			throw new JsonSyntaxException("Missing " + key + ", expected to find a Int");
		}
	}

	public static int getIntegerOrDefault(JsonObject json, String key, int defaultValue) {
		return json.has(key) ? asInteger(json.get(key), key) : defaultValue;
	}

	public static JsonObject asJsonObject(JsonElement element, String key) {
		if (element.isJsonObject()) {
			return element.getAsJsonObject();
		} else {
			throw new JsonSyntaxException("Expected " + key + " to be a JsonObject, was " + getType(element));
		}
	}

	public static JsonObject getJsonObject(JsonObject json, String key) {
		if (json.has(key)) {
			return asJsonObject(json.get(key), key);
		} else {
			throw new JsonSyntaxException("Missing " + key + ", expected to find a JsonObject");
		}
	}

	public static JsonObject getJsonObjectOrDefault(JsonObject json, String key, JsonObject defaultValue) {
		return json.has(key) ? asJsonObject(json.get(key), key) : defaultValue;
	}

	public static JsonArray asJsonArray(JsonElement element, String key) {
		if (element.isJsonArray()) {
			return element.getAsJsonArray();
		} else {
			throw new JsonSyntaxException("Expected " + key + " to be a JsonArray, was " + getType(element));
		}
	}

	public static JsonArray getJsonArray(JsonObject json, String key) {
		if (json.has(key)) {
			return asJsonArray(json.get(key), key);
		} else {
			throw new JsonSyntaxException("Missing " + key + ", expected to find a JsonArray");
		}
	}

	public static JsonArray getJsonArrayOrDefault(JsonObject json, String key, JsonArray defaultValue) {
		return json.has(key) ? asJsonArray(json.get(key), key) : defaultValue;
	}

	public static <T> T deserialize(JsonElement element, String key, JsonDeserializationContext context, Class<? extends T> type) {
		if (element != null) {
			return context.deserialize(element, type);
		} else {
			throw new JsonSyntaxException("Missing " + key);
		}
	}

	public static <T> T deserialize(JsonObject json, String key, JsonDeserializationContext context, Class<? extends T> type) {
		if (json.has(key)) {
			return deserialize(json.get(key), key, context, type);
		} else {
			throw new JsonSyntaxException("Missing " + key);
		}
	}

	public static <T> T deserializeOrDefault(JsonObject json, String key, T defaultValue, JsonDeserializationContext context, Class<? extends T> type) {
		return json.has(key) ? deserialize(json.get(key), key, context, type) : defaultValue;
	}

	public static String getType(JsonElement element) {
		String value = StringUtils.abbreviateMiddle(String.valueOf(element), "...", 10);

		if (element == null) {
			return "null (missing)";
		}
		if (element.isJsonNull()) {
			return "null (json)";
		}
		if (element.isJsonArray()) {
			return "an array (" + value + ")";
		}
		if (element.isJsonObject()) {
			return "an object (" + value + ")";
		}
		if (element.isJsonPrimitive()) {
			JsonPrimitive primitive = element.getAsJsonPrimitive();

			if (primitive.isNumber()) {
				return "a number (" + value + ")";
			}

			if (primitive.isBoolean()) {
				return "a boolean (" + value + ")";
			}
		}

		return value;
	}

	public static <T> T fromJson(Gson gson, Reader reader, Class<T> type, boolean lenient) {
		try {
			JsonReader jsonReader = new JsonReader(reader);
			jsonReader.setLenient(lenient);
			return gson.getAdapter(type).read(jsonReader);
		} catch (IOException e) {
			throw new JsonParseException(e);
		}
	}

	public static <T> T fromJson(Gson gson, Reader reader, Type type, boolean lenient) {
		try {
			JsonReader jsonReader = new JsonReader(reader);
			jsonReader.setLenient(lenient);
			return (T) gson.getAdapter(TypeToken.get(type)).read(jsonReader);
		} catch (IOException e) {
			throw new JsonParseException(e);
		}
	}

	public static <T> T fromJson(Gson gson, String s, Type type, boolean lenient) {
		return fromJson(gson, new StringReader(s), type, lenient);
	}

	public static <T> T fromJson(Gson gson, String s, Class<T> type, boolean lenient) {
		return fromJson(gson, new StringReader(s), type, lenient);
	}

	public static <T> T fromJson(Gson gson, Reader reader, Type type) {
		return fromJson(gson, reader, type, false);
	}

	public static <T> T fromJson(Gson gson, String s, Type type) {
		return fromJson(gson, s, type, false);
	}

	public static <T> T fromJson(Gson gson, Reader reader, Class<T> type) {
		return fromJson(gson, reader, type, false);
	}

	public static <T> T fromJson(Gson gson, String s, Class<T> type) {
		return fromJson(gson, s, type, false);
	}
}
