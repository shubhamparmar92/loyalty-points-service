#!/usr/bin/env python3
"""
Jira Task Creation Script
Automatically creates a hierarchy of Jira issues from the structured JSON file.
"""

import json
import os
from typing import Dict, List, Any

# Mock Jira API implementation (replace with actual Jira API calls)
class JiraClient:
    def __init__(self, project_key: str):
        self.project_key = project_key
        self.created_issues = []
        self.issue_counter = 1000
    
    def create_issue(self, issue_type: str, summary: str, description: str, 
                    priority: str, parent_key: str = None) -> Dict[str, Any]:
        """
        Mock method to create a Jira issue.
        In production, this would use the Jira REST API.
        """
        issue_key = f"{self.project_key}-{self.issue_counter}"
        self.issue_counter += 1
        
        issue = {
            "key": issue_key,
            "issue_type": issue_type,
            "summary": summary,
            "description": description,
            "priority": priority,
            "parent_key": parent_key,
            "status": "To Do"
        }
        
        self.created_issues.append(issue)
        print(f"✓ Created {issue_type}: {issue_key} - {summary}")
        if parent_key:
            print(f"  └─ Linked to parent: {parent_key}")
        
        return issue
    
    def get_summary(self) -> Dict[str, Any]:
        """
        Generate a summary report of created issues.
        """
        issue_counts = {}
        for issue in self.created_issues:
            issue_type = issue['issue_type']
            issue_counts[issue_type] = issue_counts.get(issue_type, 0) + 1
        
        return {
            "project_key": self.project_key,
            "total_issues": len(self.created_issues),
            "issue_breakdown": issue_counts,
            "issues": self.created_issues
        }


def create_jira_hierarchy(structure_file: str) -> Dict[str, Any]:
    """
    Main function to create the entire Jira issue hierarchy.
    """
    # Load the structure file
    with open(structure_file, 'r') as f:
        data = json.load(f)
    
    project_key = data.get('project_key', 'PROJ')
    jira = JiraClient(project_key)
    
    print(f"\n{'='*80}")
    print(f"Starting Jira Issue Creation for Project: {project_key}")
    print(f"{'='*80}\n")
    
    # Create Feature (Level 2)
    feature_data = data.get('feature', {})
    feature = jira.create_issue(
        issue_type=feature_data.get('issue_type', 'Feature'),
        summary=feature_data.get('summary', ''),
        description=feature_data.get('description', ''),
        priority=feature_data.get('priority', 'Medium')
    )
    
    # Create Epics (Level 1)
    for epic_data in feature_data.get('epics', []):
        print(f"\n{'-'*80}")
        epic = jira.create_issue(
            issue_type=epic_data.get('issue_type', 'Epic'),
            summary=epic_data.get('summary', ''),
            description=epic_data.get('description', ''),
            priority=epic_data.get('priority', 'Medium'),
            parent_key=feature['key']
        )
        
        # Create Stories (Level 0)
        for story_data in epic_data.get('stories', []):
            print(f"\n  {'-'*76}")
            story = jira.create_issue(
                issue_type=story_data.get('issue_type', 'Story'),
                summary=story_data.get('summary', ''),
                description=story_data.get('description', ''),
                priority=story_data.get('priority', 'Medium'),
                parent_key=epic['key']
            )
            
            # Create Sub-tasks (Level -1)
            for subtask_data in story_data.get('subtasks', []):
                jira.create_issue(
                    issue_type=subtask_data.get('issue_type', 'Sub-task'),
                    summary=subtask_data.get('summary', ''),
                    description=subtask_data.get('description', ''),
                    priority=subtask_data.get('priority', 'Medium'),
                    parent_key=story['key']
                )
    
    # Generate summary
    summary = jira.get_summary()
    
    print(f"\n{'='*80}")
    print(f"Jira Issue Creation Complete!")
    print(f"{'='*80}")
    print(f"\nProject Key: {summary['project_key']}")
    print(f"Total Issues Created: {summary['total_issues']}")
    print(f"\nBreakdown by Issue Type:")
    for issue_type, count in summary['issue_breakdown'].items():
        print(f"  - {issue_type}: {count}")
    print(f"\n{'='*80}\n")
    
    return summary


if __name__ == "__main__":
    # Path to the structure file
    structure_file = os.path.join(
        os.path.dirname(__file__),
        'jira_tasks_structure.json'
    )
    
    # Create the hierarchy
    summary = create_jira_hierarchy(structure_file)
    
    # Save the summary report
    summary_file = os.path.join(
        os.path.dirname(__file__),
        'jira_creation_summary.json'
    )
    
    with open(summary_file, 'w') as f:
        json.dump(summary, indent=2, fp=f)
    
    print(f"Summary report saved to: {summary_file}")
