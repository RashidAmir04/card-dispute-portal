trigger EscalateDisputeCase on Case (before insert) {
    for (Case c : Trigger.new) {
        if (c.Priority == 'High' && c.Subject != null && c.Subject.startsWith('Card dispute')) {
            c.Status = 'Escalated';
        }
    }
}
