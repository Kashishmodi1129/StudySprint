package com.studysprint.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.studysprint.app.R;
import com.studysprint.app.activities.MainActivity;
import com.studysprint.app.adapters.ChatMessageAdapter;
import com.studysprint.app.model.ChatMessage;
import com.studysprint.app.repository.StudyRepository;
import com.studysprint.app.utils.DateUtils;
import com.studysprint.app.utils.TaskbotEngine;

import java.util.List;
import java.util.UUID;

/**
 * Screen 3: Taskbot local study assistant interface featuring circuit illustration,
 * suggested quick prompts, and live local Java task/exam guidance.
 */
public class TaskbotFragment extends Fragment {

    private final StudyRepository repository = StudyRepository.getInstance();

    private LinearLayout layoutHero;
    private RecyclerView rvChat;
    private EditText etInput;
    private ChatMessageAdapter chatAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_taskbot, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        layoutHero = view.findViewById(R.id.layoutTaskbotHero);
        rvChat = view.findViewById(R.id.rvChatMessages);
        etInput = view.findViewById(R.id.etTaskbotInput);

        chatAdapter = new ChatMessageAdapter();
        rvChat.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvChat.setAdapter(chatAdapter);

        view.findViewById(R.id.btnTaskbotBack).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToHome();
            }
        });

        view.findViewById(R.id.btnResetChat).setOnClickListener(v -> {
            repository.getChatHistory().clear();
            // Clear via repo reset of chat only
            resetConversationView();
        });

        view.findViewById(R.id.chipPromptPlan).setOnClickListener(v -> sendUserMessage(getString(R.string.prompt_plan_day)));
        view.findViewById(R.id.chipPromptPending).setOnClickListener(v -> sendUserMessage(getString(R.string.prompt_pending_tasks)));
        view.findViewById(R.id.chipPromptExams).setOnClickListener(v -> sendUserMessage(getString(R.string.prompt_upcoming_exams)));
        view.findViewById(R.id.chipPromptMarks).setOnClickListener(v -> sendUserMessage(getString(R.string.prompt_marks_summary)));

        view.findViewById(R.id.btnTaskbotSend).setOnClickListener(v -> submitTypedInput());
        etInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitTypedInput();
                return true;
            }
            return false;
        });

        renderChatState();
    }

    private void resetConversationView() {
        repository.clearChatHistory();
        renderChatState();
    }

    private void submitTypedInput() {
        String text = etInput.getText() == null ? "" : etInput.getText().toString().trim();
        if (text.isEmpty()) return;
        etInput.setText("");
        sendUserMessage(text);
    }

    private void sendUserMessage(String query) {
        String time = DateUtils.getCurrentTimeFormatted();
        repository.addChatMessage(new ChatMessage(
                "msg_" + UUID.randomUUID().toString().substring(0, 6),
                query,
                true,
                time
        ));
        renderChatState();

        TaskbotEngine.generateReplyAsync(query, repository, reply -> {
            if (!isAdded()) return;
            repository.addChatMessage(new ChatMessage(
                    "msg_" + UUID.randomUUID().toString().substring(0, 6),
                    reply,
                    false,
                    DateUtils.getCurrentTimeFormatted()
            ));
            renderChatState();
        });
    }

    private void renderChatState() {
        List<ChatMessage> messages = repository.getChatHistory();
        if (messages.isEmpty()) {
            layoutHero.setVisibility(View.VISIBLE);
            rvChat.setVisibility(View.GONE);
        } else {
            layoutHero.setVisibility(View.GONE);
            rvChat.setVisibility(View.VISIBLE);
            chatAdapter.submitList(messages);
            rvChat.scrollToPosition(messages.size() - 1);
        }
    }
}
