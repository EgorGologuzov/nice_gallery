package com.nti.nice_gallery.views;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.data.ManagerOfDatabase;
import com.nti.nice_gallery.models.ModelFilesActionResponse;
import com.nti.nice_gallery.utils.Convert;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfNotifications;
import com.nti.nice_gallery.utils.ReadOnlyList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ViewFilesOperations extends LinearLayout {

    public ViewFilesOperations(Context context) {
        super(context);
        init();
    }

    public ViewFilesOperations(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ViewFilesOperations(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        inflate(getContext(), R.layout.view_files_operations, this);

        Convert convert = new Convert(getContext());
        ManagerOfNotifications managerOfNotifications = new ManagerOfNotifications(getContext());
        ManagerOfDialogs managerOfDialogs = new ManagerOfDialogs(getContext());
        ManagerOfDatabase managerOfDatabase = new ManagerOfDatabase(getContext());

        Button buttonLogs = findViewById(R.id.buttonLogs);

        buttonLogs.setOnClickListener(btn -> {
            ReadOnlyList<ModelFilesActionResponse> responses = managerOfDatabase.restoreFilesActionResponses();
            if (responses.isEmpty()) {
                managerOfNotifications.showToast(R.string.toast_no_records);
                return;
            }

            List<String> times = new ArrayList<>();
            HashMap<String, ModelFilesActionResponse> map = new HashMap<>();

            for (ModelFilesActionResponse response : responses) {
                String time = convert.dateToDateTimeString(response.startAction, true);
                times.add(time);
                map.put(time, response);
            }

            managerOfDialogs.showChooseOne(
                    R.string.dialog_title_choose_operation,
                    times.toArray(new String[0]),
                    0,
                    chosenTimeIndex -> {
                        String chosenTime = times.get(chosenTimeIndex);
                        managerOfDialogs.showActionReport(map.get(chosenTime));
                    }
            );
        });
    }
}
