package com.fahad.wijha.core

/** Mean Earth radius in meters; the value used by the haversine distance. */
const val EARTH_MEAN_RADIUS_METERS: Double = 6_371_008.8

/** Distance below which the user is treated as arrived, in meters. */
const val ARRIVAL_RADIUS_METERS: Double = 20.0

/** Two saved locations closer than this, in meters, are treated as the same place. */
const val DUPLICATE_RADIUS_METERS: Double = 100.0

/** Accuracy in meters above which a position fix is not trusted. */
const val ACCURACY_DISCARD_THRESHOLD_METERS: Double = 30.0

/** Ground speed in meters per second above which movement direction is trusted over the compass. */
const val MOVEMENT_HEADING_MIN_SPEED_MPS: Double = 3.0

/** Relative angle in degrees below which the arrow is treated as pointing straight ahead. */
const val ARROW_DEAD_ZONE_DEGREES: Double = 3.0

/** Relative angle at or below which the instruction reads straight ahead. */
const val INSTRUCTION_STRAIGHT_MAX_DEGREES: Double = 20.0

/** Relative angle at or above which the instruction tells the user to turn around. */
const val INSTRUCTION_TURN_AROUND_MIN_DEGREES: Double = 150.0

/** Default number of samples the arrow smoothing averages over. */
const val DEFAULT_ANGLE_WINDOW_SIZE: Int = 5

const val MIN_LATITUDE_DEGREES: Double = -90.0
const val MAX_LATITUDE_DEGREES: Double = 90.0
const val MIN_LONGITUDE_DEGREES: Double = -180.0
const val MAX_LONGITUDE_DEGREES: Double = 180.0
