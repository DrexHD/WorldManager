pluginManagement {
	repositories {
		maven ("https://maven.fabricmc.net/")
		mavenCentral()
		gradlePluginPortal()
	}
}

plugins {
	id("dev.kikugie.stonecutter") version "0.10.1"
}

stonecutter {
	create(rootProject) {
		versions("26.1", "26.2", "26.3", "26.4")
		vcsVersion = "26.4"
	}
}
