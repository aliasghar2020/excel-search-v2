#!/usr/bin/env sh
# Simple wrapper to run gradle
exec java -classpath "app/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
