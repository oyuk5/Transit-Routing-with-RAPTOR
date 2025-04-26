# GTFS Route Planner Implementation Documentation

## Table of Contents
1. [Overview](#overview)
2. [Backend Implementation](#backend-implementation)
   - [GTFS Data Parsing](#gtfs-data-parsing)
   - [Route Finding Algorithm](#route-finding-algorithm)
   - [JSON Interface](#json-interface)
3. [GUI Implementation](#gui-implementation)
   - [UI Styling and Layout](#ui-styling-and-layout)
   - [Route Visualization](#route-visualization)
   - [Interactive Elements](#interactive-elements)
4. [Debugging and Improvements](#debugging-and-improvements)
5. [How to Use](#how-to-use)
6. [Technical Details](#technical-details)

## Overview

This document outlines the complete implementation of a public transit route planner using GTFS (General Transit Feed Specification) data. The implementation includes:

- Backend route-finding algorithm using GTFS data
- JSON command interface for processing requests
- Interactive GUI with map visualization
- GTFS data loading functionality
- Complete route display with walking and transit segments

The system follows the specifications in the project manual for "Stopocalypse Now" and handles all required components for Phase 2 of the project.

## Backend Implementation

### GTFS Data Parsing

#### `ZipToDatabase` Class Modifications

The existing `ZipToDatabase` class was used as the foundation for loading GTFS data into the database. This class:

- Extracts data from a GTFS zip file
- Creates appropriate database tables if they don't exist
- Parses and inserts data into SQLite tables

No major modifications were needed for this class, as it already handled the core functionality correctly. It's called when the user loads GTFS data through the GUI.



### JSON Interface

#### `RoutingEngine` Class Implementation

The `RoutingEngine` class was updated to match the project requirements:

1. **Request Processing**:
   - Handles all required JSON commands: `load`, `routeFrom`, `ping`
   - Validates request formats and parameters
   - Returns appropriate responses for each command

2. **Error Handling**:
   - Handles syntax errors, missing parameters, and invalid formats
   - Provides clear error messages following the specification
   - Distinguishes between fatal and non-fatal errors

3. **Response Formatting**:
   - Formats all responses according to the project manual
   - Includes required fields for routes, steps, and errors
   - Uses the JSON Lines format as specified

4. **Database Connectivity**:
   - Manages connection to the SQLite database
   - Clears existing data when loading new GTFS files
   - Handles exceptions appropriately

## GUI Implementation

### UI Styling and Layout

#### `RouteActionPanel` Class Enhancements

The `RouteActionPanel` class was completely redesigned for better usability and aesthetics:

1. **Overall Layout**:
   - Added proper spacing and margins using EmptyBorder
   - Implemented BoxLayout for vertical arrangement of components
   - Added title label with larger font for better hierarchy

2. **Panels and Grouping**:
   - Added bordered panels for start and end locations
   - Created distinct sections with titled borders
   - Implemented a route details panel with scrolling capability

3. **Styling Elements**:
   - Added custom colors for buttons and borders
   - Used consistent font styling across the interface
   - Set up proper alignment and dimensions for panels

4. **Visual Feedback**:
   - Added dialog messages for operations and errors
   - Implemented a detailed route summary area
   - Provided clear visual separation between UI sections

### Route Visualization

#### Map Display Implementation

The route visualization on the map was implemented from scratch:

1. **Route Drawing**:
   - Created a custom Painter implementation to draw route lines
   - Used GeoPosition to screen coordinate conversion
   - Implemented efficient drawing with proper Graphics2D handling

2. **Waypoints**:
   - Added waypoints for all route points using WaypointPainter
   - Converted coordinates from the route to appropriate formats
   - Implemented proper handling of different coordinate types

3. **Map Navigation**:
   - Added automatic centering on the route
   - Set appropriate zoom level for route visibility
   - Maintained existing map interaction capabilities

4. **Layering**:
   - Used CompoundPainter to combine route lines and waypoints
   - Maintained proper drawing order for visual clarity
   - Integrated with existing map component

### Interactive Elements

#### User Interaction Components

The interactive elements of the GUI were enhanced significantly:

1. **GTFS Data Loading**:
   - Added a dedicated "Load GTFS Data" button
   - Implemented a file chooser with ZIP file filtering
   - Added progress and status messages for data loading

2. **Coordinate Selection**:
   - Enhanced the existing coordinate selection panels
   - Added visual grouping with titled borders
   - Maintained compatibility with existing map interaction

3. **Route Planning Button**:
   - Styled the "Plan Route" button for prominence
   - Added proper error checking and validation
   - Improved error messages for better user feedback

4. **Route Details Display**:
   - Created a scrollable text area for route details
   - Formatted route steps in a readable structure
   - Added total journey time calculation and display

## Debugging and Improvements

### Debugging Enhancements

Several debugging improvements were added to the system:

1. **Detailed Logging**:
   - Added DEBUG level logging throughout the route finding process
   - Logged key decision points and intermediate results
   - Added information about stops, distances, and queries

2. **Database Verification**:
   - Added a check to verify GTFS data exists in the database
   - Reports the number of stops found in the database
   - Provides clear error messages if data is missing

3. **SQL Query Debugging**:
   - Added logging of SQL queries and parameters
   - Improved error handling for SQL exceptions
   - Added fallback queries for common edge cases

