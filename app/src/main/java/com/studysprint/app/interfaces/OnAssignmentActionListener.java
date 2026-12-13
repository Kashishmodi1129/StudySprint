package com.studysprint.app.interfaces;

import com.studysprint.app.model.Assignment;

public interface OnAssignmentActionListener {
    void onAssignmentClick(Assignment assignment);
    void onAssignmentToggleComplete(Assignment assignment);
    void onAssignmentDelete(Assignment assignment);
}
