package com.nti.nice_gallery.views.buttons;

import android.content.Context;
import android.util.AttributeSet;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.data.ManagerOfFiles;
import com.nti.nice_gallery.models.ModelFilesActionRequest;
import com.nti.nice_gallery.models.ModelFilesActionResponse;
import com.nti.nice_gallery.models.ModelMediaFile;
import com.nti.nice_gallery.models.ModelProgress;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfNotifications;
import com.nti.nice_gallery.utils.ManagerOfThreads;
import com.nti.nice_gallery.utils.ReadOnlyList;

import java.util.HashMap;
import java.util.function.Consumer;

public class ButtonDeleteFiles extends ButtonBase {

    private HashMap<String, ModelMediaFile> files;
    private ModelFilesActionRequest request;

    private ManagerOfDialogs managerOfDialogs;
    private ManagerOfNotifications managerOfNotifications;
    private ManagerOfFiles managerOfFiles;

    private Consumer<ButtonDeleteFiles> onOperationStartListener;

    public ButtonDeleteFiles(Context context) {
        super(context);
        init();
    }

    public ButtonDeleteFiles(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ButtonDeleteFiles(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        managerOfDialogs = new ManagerOfDialogs(getContext());
        managerOfNotifications = new ManagerOfNotifications(getContext());
        managerOfFiles = new ManagerOfFiles(getContext());
        setImageResource(R.drawable.baseline_delete_forever_24);
        setOnClickListener(v -> onClick());
    }

    public void setFiles(HashMap<String, ModelMediaFile> files) {
        this.files = files;
    }

    public void setOnOperationStartListener(Consumer<ButtonDeleteFiles> l) {
        onOperationStartListener = l;
    }

    private void onClick() {
        if (files == null || files.isEmpty()) {
            managerOfNotifications.showToast(R.string.toast_select_files);
            return;
        }

        Runnable onActionConfirm = () -> {
            managerOfNotifications.showToast(R.string.message_operation_started_in_bg);
            managerOfFiles.executeAction(request);
            if (onOperationStartListener != null) {
                onOperationStartListener.accept(this);
            }
        };

        request = new ModelFilesActionRequest(
                ModelFilesActionRequest.FilesAction.Delete,
                new ReadOnlyList<>(files.values()),
                null,
                null
        );

        managerOfDialogs.showActionConfirm(request, onActionConfirm, null);
    }
}
