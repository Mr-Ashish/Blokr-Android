#!/bin/bash

# Documentation Update and Maintenance Script for Blokr Android
# This script helps maintain up-to-date documentation by checking for changes
# in the codebase and suggesting documentation updates.

set -e

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DOCS_DIR="$PROJECT_ROOT/docs"
APP_DIR="$PROJECT_ROOT/app"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
BUILD_GRADLE="$APP_DIR/build.gradle.kts"
VERSION_CATALOG="$PROJECT_ROOT/gradle/libs.versions.toml"
CHANGELOG="$PROJECT_ROOT/CHANGELOG.md"

echo -e "${BLUE}🔍 Blokr Documentation Maintenance Script${NC}"
echo "================================================"

# Function to extract version information
extract_version_info() {
    local version_name=""
    local version_code=""
    
    if [[ -f "$BUILD_GRADLE" ]]; then
        version_name=$(grep -E "versionName\s*=" "$BUILD_GRADLE" | sed -E 's/.*versionName\s*=\s*"([^"]+)".*/\1/')
        version_code=$(grep -E "versionCode\s*=" "$BUILD_GRADLE" | sed -E 's/.*versionCode\s*=\s*([0-9]+).*/\1/')
    fi
    
    echo "$version_name,$version_code"
}

# Function to check if documentation needs updates
check_version_consistency() {
    echo -e "${YELLOW}🔍 Checking version consistency...${NC}"
    
    local version_info=$(extract_version_info)
    local version_name=$(echo "$version_info" | cut -d',' -f1)
    local version_code=$(echo "$version_info" | cut -d',' -f2)
    
    echo "Current app version: $version_name (code: $version_code)"
    
    # Check if docs mention the current version
    local docs_needing_update=()
    
    for doc_file in "$DOCS_DIR"/*.md; do
        if [[ -f "$doc_file" ]]; then
            local filename=$(basename "$doc_file")
            
            # Skip README as it's auto-updated
            if [[ "$filename" == "README.md" ]]; then
                continue
            fi
            
            # Check if file contains version references that might be outdated
            if grep -q "Version.*:" "$doc_file" || grep -q "v[0-9]\+\.[0-9]\+\.[0-9]\+" "$doc_file"; then
                if ! grep -q "$version_name" "$doc_file"; then
                    docs_needing_update+=("$filename")
                fi
            fi
        fi
    done
    
    if [[ ${#docs_needing_update[@]} -gt 0 ]]; then
        echo -e "${YELLOW}⚠️  Documents that may need version updates:${NC}"
        for doc in "${docs_needing_update[@]}"; do
            echo "  - $doc"
        done
        return 1
    else
        echo -e "${GREEN}✅ Version consistency check passed${NC}"
        return 0
    fi
}

# Function to check dependency updates
check_dependency_updates() {
    echo -e "${YELLOW}🔍 Checking for dependency updates...${NC}"
    
    if [[ -f "$VERSION_CATALOG" ]]; then
        # Extract major dependencies and their versions
        local deps_changed=false
        local temp_file=$(mktemp)
        
        # Check if any major dependencies have been updated recently
        grep -E "(kotlin|compose|hilt|room|work)" "$VERSION_CATALOG" > "$temp_file" || true
        
        if [[ -s "$temp_file" ]]; then
            echo "Current major dependency versions:"
            while IFS= read -r line; do
                echo "  $line"
            done < "$temp_file"
            
            # Check if build configuration docs need updates
            if [[ -f "$DOCS_DIR/04-build-configuration.md" ]]; then
                local outdated_deps=()
                
                # Check Kotlin version
                local current_kotlin=$(grep "kotlin.*=" "$VERSION_CATALOG" | head -1 | sed -E 's/.*=\s*"([^"]+)".*/\1/')
                if ! grep -q "$current_kotlin" "$DOCS_DIR/04-build-configuration.md"; then
                    outdated_deps+=("Kotlin: $current_kotlin")
                fi
                
                # Check Compose version
                local current_compose=$(grep "composeBom.*=" "$VERSION_CATALOG" | sed -E 's/.*=\s*"([^"]+)".*/\1/')
                if ! grep -q "$current_compose" "$DOCS_DIR/04-build-configuration.md"; then
                    outdated_deps+=("Compose BOM: $current_compose")
                fi
                
                if [[ ${#outdated_deps[@]} -gt 0 ]]; then
                    echo -e "${YELLOW}⚠️  Build configuration docs may need updates for:${NC}"
                    for dep in "${outdated_deps[@]}"; do
                        echo "  - $dep"
                    done
                    deps_changed=true
                fi
            fi
        fi
        
        rm -f "$temp_file"
        
        if [[ "$deps_changed" = false ]]; then
            echo -e "${GREEN}✅ Dependency documentation is up to date${NC}"
        fi
        
        return 0
    else
        echo -e "${RED}❌ Version catalog not found${NC}"
        return 1
    fi
}

# Function to validate documentation structure
validate_docs_structure() {
    echo -e "${YELLOW}🔍 Validating documentation structure...${NC}"
    
    local required_docs=(
        "README.md"
        "01-project-overview.md"
        "02-architecture.md"
        "03-setup-and-installation.md"
        "04-build-configuration.md"
        "05-development-workflow.md"
        "06-testing-guide.md"
        "07-api-documentation.md"
        "08-deployment-guide.md"
        "09-troubleshooting.md"
        "10-contributing.md"
    )
    
    local missing_docs=()
    
    for doc in "${required_docs[@]}"; do
        if [[ ! -f "$DOCS_DIR/$doc" ]]; then
            missing_docs+=("$doc")
        fi
    done
    
    if [[ ${#missing_docs[@]} -gt 0 ]]; then
        echo -e "${RED}❌ Missing documentation files:${NC}"
        for doc in "${missing_docs[@]}"; do
            echo "  - $doc"
        done
        return 1
    else
        echo -e "${GREEN}✅ All required documentation files exist${NC}"
        return 0
    fi
}

# Function to check for broken internal links
check_internal_links() {
    echo -e "${YELLOW}🔍 Checking internal documentation links...${NC}"
    
    local broken_links=()
    
    for doc_file in "$DOCS_DIR"/*.md; do
        if [[ -f "$doc_file" ]]; then
            local filename=$(basename "$doc_file")
            
            # Extract markdown links pointing to other docs
            while IFS= read -r line; do
                if [[ "$line" =~ \[.*\]\(\.\/([^)]+\.md)\) ]]; then
                    local linked_file="${BASH_REMATCH[1]}"
                    if [[ ! -f "$DOCS_DIR/$linked_file" ]]; then
                        broken_links+=("$filename -> $linked_file")
                    fi
                fi
            done < "$doc_file"
        fi
    done
    
    if [[ ${#broken_links[@]} -gt 0 ]]; then
        echo -e "${RED}❌ Broken internal links found:${NC}"
        for link in "${broken_links[@]}"; do
            echo "  - $link"
        done
        return 1
    else
        echo -e "${GREEN}✅ All internal links are valid${NC}"
        return 0
    fi
}

# Function to update last modified dates
update_last_modified() {
    echo -e "${YELLOW}🔄 Updating last modified dates...${NC}"
    
    local current_date=$(date +"%Y-%m-%d")
    local updated_files=()
    
    for doc_file in "$DOCS_DIR"/*.md; do
        if [[ -f "$doc_file" ]]; then
            local filename=$(basename "$doc_file")
            
            # Check if file has a "Last Updated" line
            if grep -q "Last Updated" "$doc_file"; then
                # Update the date
                if sed -i.bak "s/\*\*Last Updated\*\*:.*/\*\*Last Updated\*\*: $current_date/" "$doc_file"; then
                    updated_files+=("$filename")
                    rm -f "$doc_file.bak"
                fi
            fi
        fi
    done
    
    if [[ ${#updated_files[@]} -gt 0 ]]; then
        echo -e "${GREEN}✅ Updated last modified dates in:${NC}"
        for file in "${updated_files[@]}"; do
            echo "  - $file"
        done
    else
        echo -e "${BLUE}ℹ️  No files needed date updates${NC}"
    fi
}

# Function to generate documentation summary
generate_doc_summary() {
    echo -e "${YELLOW}📊 Generating documentation summary...${NC}"
    
    local total_docs=0
    local total_lines=0
    local total_size=0
    
    for doc_file in "$DOCS_DIR"/*.md; do
        if [[ -f "$doc_file" ]]; then
            ((total_docs++))
            local lines=$(wc -l < "$doc_file")
            local size=$(wc -c < "$doc_file")
            total_lines=$((total_lines + lines))
            total_size=$((total_size + size))
        fi
    done
    
    local size_kb=$((total_size / 1024))
    
    echo "📊 Documentation Statistics:"
    echo "  - Total documents: $total_docs"
    echo "  - Total lines: $total_lines"
    echo "  - Total size: ${size_kb}KB"
    
    # Check for large files (>500 lines)
    echo ""
    echo "📄 Document sizes:"
    for doc_file in "$DOCS_DIR"/*.md; do
        if [[ -f "$doc_file" ]]; then
            local filename=$(basename "$doc_file")
            local lines=$(wc -l < "$doc_file")
            local size_indicator=""
            
            if [[ $lines -gt 500 ]]; then
                size_indicator=" ${RED}(large)${NC}"
            elif [[ $lines -gt 300 ]]; then
                size_indicator=" ${YELLOW}(medium)${NC}"
            else
                size_indicator=" ${GREEN}(small)${NC}"
            fi
            
            printf "  - %-30s %4d lines%s\n" "$filename" "$lines" "$size_indicator"
        fi
    done
}

# Function to check for TODO items in documentation
check_todos() {
    echo -e "${YELLOW}🔍 Checking for TODO items in documentation...${NC}"
    
    local todo_items=()
    
    for doc_file in "$DOCS_DIR"/*.md; do
        if [[ -f "$doc_file" ]]; then
            local filename=$(basename "$doc_file")
            
            # Look for TODO, FIXME, or similar markers
            while IFS= read -r line_num; do
                local line_content=$(sed -n "${line_num}p" "$doc_file")
                todo_items+=("$filename:$line_num - $line_content")
            done < <(grep -n -i "TODO\|FIXME\|XXX\|HACK" "$doc_file" | cut -d: -f1)
        fi
    done
    
    if [[ ${#todo_items[@]} -gt 0 ]]; then
        echo -e "${YELLOW}📝 TODO items found:${NC}"
        for item in "${todo_items[@]}"; do
            echo "  - $item"
        done
    else
        echo -e "${GREEN}✅ No TODO items found in documentation${NC}"
    fi
}

# Function to create maintenance report
create_maintenance_report() {
    local report_file="$PROJECT_ROOT/docs-maintenance-report.md"
    local current_date=$(date +"%Y-%m-%d %H:%M:%S")
    
    cat > "$report_file" << EOF
# Documentation Maintenance Report

**Generated**: $current_date
**Script Version**: 1.0

## Summary

This report was automatically generated to help maintain the Blokr Android documentation.

## Checks Performed

EOF
    
    echo "📄 Created maintenance report: $report_file"
}

# Main execution function
main() {
    echo "Starting documentation maintenance checks..."
    echo ""
    
    local checks_passed=0
    local total_checks=0
    
    # Run all checks
    ((total_checks++))
    if validate_docs_structure; then
        ((checks_passed++))
    fi
    echo ""
    
    ((total_checks++))
    if check_internal_links; then
        ((checks_passed++))
    fi
    echo ""
    
    ((total_checks++))
    if check_version_consistency; then
        ((checks_passed++))
    fi
    echo ""
    
    ((total_checks++))
    if check_dependency_updates; then
        ((checks_passed++))
    fi
    echo ""
    
    # These always "pass" but provide information
    check_todos
    echo ""
    
    generate_doc_summary
    echo ""
    
    # Update dates if requested
    if [[ "$1" == "--update-dates" ]]; then
        update_last_modified
        echo ""
    fi
    
    # Summary
    echo "================================================"
    echo -e "${BLUE}📊 Maintenance Summary${NC}"
    echo "  Checks passed: $checks_passed/$total_checks"
    
    if [[ $checks_passed -eq $total_checks ]]; then
        echo -e "${GREEN}✅ All checks passed! Documentation is in good shape.${NC}"
        exit 0
    else
        echo -e "${YELLOW}⚠️  Some issues found. Please review the output above.${NC}"
        exit 1
    fi
}

# Help function
show_help() {
    cat << EOF
Documentation Maintenance Script for Blokr Android

Usage: $0 [OPTIONS]

Options:
  --update-dates    Update "Last Updated" dates in documentation files
  --help           Show this help message

Examples:
  $0                     # Run all checks
  $0 --update-dates      # Run checks and update modification dates

This script performs the following checks:
  - Validates documentation structure
  - Checks internal links
  - Verifies version consistency
  - Checks for dependency updates
  - Identifies TODO items
  - Generates documentation statistics

EOF
}

# Handle command line arguments
case "${1:-}" in
    --help|-h)
        show_help
        exit 0
        ;;
    --update-dates)
        main --update-dates
        ;;
    "")
        main
        ;;
    *)
        echo -e "${RED}❌ Unknown option: $1${NC}"
        echo ""
        show_help
        exit 1
        ;;
esac