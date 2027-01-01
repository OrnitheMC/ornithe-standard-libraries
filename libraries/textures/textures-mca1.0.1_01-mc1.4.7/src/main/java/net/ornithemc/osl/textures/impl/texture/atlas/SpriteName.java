package net.ornithemc.osl.textures.impl.texture.atlas;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.core.impl.util.NamespacedIdentifierParseException;

public final class SpriteName implements Comparable<SpriteName> {

	private static final Map<String, SpriteName> STRINGS = new HashMap<>();
	private static final Map<NamespacedIdentifier, SpriteName> IDENTIFIERS = new HashMap<>();

	static SpriteName of(String name) {
		if (name.indexOf(NamespacedIdentifier.SEPARATOR) > 0) {
			try {
				return of(NamespacedIdentifiers.parse(name));
			} catch (NamespacedIdentifierParseException e) {
			}
		}

		return STRINGS.computeIfAbsent(name, SpriteName::new);
	}

	static SpriteName of(NamespacedIdentifier identifier) {
		return IDENTIFIERS.computeIfAbsent(identifier, SpriteName::new);
	}

	private final String string;
	private final NamespacedIdentifier identifier;

	private SpriteName(String string) {
		this.string = string;
		this.identifier = null;
	}

	private SpriteName(NamespacedIdentifier identifier) {
		this.string = null;
		this.identifier = identifier;
	}

	@Override
	public int hashCode() {
		return this.string != null ? this.string.hashCode() : this.identifier.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (this.getClass() != o.getClass()) {
			return false;
		}

		SpriteName that = (SpriteName) o;
		return Objects.equals(this.string(), that.string()) && Objects.equals(this.identifier(), that.identifier());
	}

	@Override
	public String toString() {
		return this.string != null ? this.string : this.identifier.toString();
	}

	@Override
	public int compareTo(SpriteName that) {
		if (this.string != null && that.string != null) {
			return this.string.compareTo(that.string);
		} else if (this.identifier != null && that.identifier != null) {
			return NamespacedIdentifiers.COMPARATOR.compare(this.identifier, that.identifier);
		} else {
			return this.toString().compareTo(that.toString());
		}
	}

	public String string() {
		return this.string;
	}

	public NamespacedIdentifier identifier() {
		return this.identifier;
	}

	public boolean isNamespaced() {
		return this.identifier != null;
	}
}
