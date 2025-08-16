# Project Overview

## 🎯 What is Blokr?

**Blokr** is a privacy-first Android productivity app designed to help users stay focused by blocking distracting apps and websites. Unlike other blocking apps, Blokr emphasizes user compassion with motivational block screens and AI-powered recommendations while maintaining strict privacy standards.

## 🌟 Key Features

### Core Blocking Functionality
- **App Blocking**: Block access to distracting mobile applications
- **Website Blocking**: Block distracting websites and domains
- **Schedule-Based Blocking**: Set up automatic blocking during specific time periods
- **Focus Sessions**: Temporary blocking sessions for immediate focus needs

### User Experience
- **Motivational Block Screens**: Supportive messages instead of harsh restrictions
- **Customizable Interfaces**: Personalized themes and motivation messages
- **Progress Tracking**: Statistics and insights about focus habits
- **Accessibility Support**: Full accessibility features for inclusive design

### Privacy & Security
- **Local-First Processing**: All data stays on the device
- **No Cloud Dependency**: Core functionality works entirely offline
- **Encrypted Storage**: Sensitive data is encrypted using Android Keystore
- **Minimal Permissions**: Only essential permissions are requested

### Device Compatibility
- **OEM Optimization**: Works reliably across Samsung, Xiaomi, OnePlus, and other manufacturers
- **Battery Optimization Handling**: Guidance for users to exempt the app from battery restrictions
- **Accessibility Service Integration**: Robust blocking using Android's accessibility framework

## 🏗️ Technical Stack

### Frontend
- **Jetpack Compose**: Modern declarative UI framework
- **Material Design 3**: Latest Material Design guidelines
- **Navigation Component**: Type-safe navigation between screens

### Backend & Data
- **Room Database**: Local SQLite database with type-safe queries
- **Clean Architecture**: Separation of concerns with domain, data, and presentation layers
- **MVVM Pattern**: ViewModel-based state management
- **Coroutines & Flow**: Reactive programming with Kotlin coroutines

### Services & Background Processing
- **Accessibility Service**: Core blocking mechanism
- **WorkManager**: Scheduled tasks and background processing
- **Foreground Service**: Persistent blocking service

### Development Tools
- **Hilt**: Dependency injection framework
- **Kotlin Serialization**: JSON parsing and data serialization
- **Gradle Version Catalogs**: Centralized dependency management

## 🎯 Project Goals

### Primary Objectives
1. **Reliable Blocking**: Ensure blocking works consistently across all Android devices and OEMs
2. **Privacy Protection**: Keep all user data local and secure
3. **User Compassion**: Provide supportive, non-punitive user experience
4. **Performance Excellence**: Maintain smooth performance with minimal battery impact

### Success Metrics
- **Blocking Reliability**: 99%+ success rate in blocking configured apps
- **User Retention**: Focus on long-term user engagement through positive reinforcement
- **Performance**: App startup under 2 seconds, minimal memory footprint
- **Compatibility**: Support for 95%+ of Android devices (API 24+)

## 📱 Target Audience

### Primary Users
- **Students**: Need to focus during study sessions
- **Professionals**: Want to eliminate workplace distractions
- **Digital Wellness Enthusiasts**: Seeking healthier phone usage patterns

### User Personas
1. **Sarah the Student**: Needs to block social media during study hours
2. **Mike the Manager**: Wants to eliminate work distractions during focus time
3. **Emma the Parent**: Seeking balance between connected and focused time

## 🔄 Development Philosophy

### Core Principles
- **Privacy First**: User data sovereignty is non-negotiable
- **Reliability Over Features**: Core functionality must work perfectly before adding new features
- **Inclusive Design**: Accessibility and usability for all users
- **Sustainable Development**: Clean code, comprehensive testing, and maintainable architecture

### Quality Standards
- **Code Coverage**: Minimum 80% test coverage for core functionality
- **Performance**: Regular performance monitoring and optimization
- **Security**: Regular security audits and privacy reviews
- **Accessibility**: WCAG 2.1 AA compliance for all UI components

## 🚀 Roadmap & Future Vision

### Version 1.x (Current)
- Core blocking functionality
- Basic scheduling
- Local data storage
- Accessibility service integration

### Version 2.x (Planned)
- Advanced AI recommendations
- Enhanced statistics and insights
- Cloud backup (optional, encrypted)
- Widget support

### Long-term Vision
- Cross-platform support (iOS, Web)
- Community features (shared focus goals)
- Integration with productivity tools
- Advanced behavioral insights

## 📊 Project Status

### Current State
- **Development Phase**: Beta
- **Core Features**: Complete
- **Testing Coverage**: 75%
- **Documentation**: In Progress

### Known Limitations
- Hilt dependency injection temporarily disabled for build compatibility
- Limited OEM-specific optimizations
- Basic UI theme implementation

### Next Milestones
1. Complete comprehensive testing suite
2. Implement full Hilt integration
3. Enhanced OEM compatibility
4. Performance optimization
5. Beta testing program

---

**Project Repository**: `com.microapplab.blokr`  
**License**: Proprietary  
**Last Updated**: 2025-08-16